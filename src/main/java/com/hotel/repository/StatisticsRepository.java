package com.hotel.repository;

import com.hotel.database.ConnectionFactory;
import com.hotel.dto.DashboardStatistics;
import com.hotel.dto.HotelStatistics;
import com.hotel.dto.MonthlyRevenue;
import com.hotel.dto.StatusCount;
import com.hotel.exception.DatabaseException;

import java.sql.*;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides aggregated statistical data for the application dashboard.
 */
public class StatisticsRepository {

    /**
     * Retrieves the main dashboard statistics.
     *
     * @param hotelId the hotel identifier, or null for all hotels
     * @return the aggregated dashboard statistics
     * @throws DatabaseException if the retrieval fails
     */
    public DashboardStatistics findDashboardStatistics(Integer hotelId) {

        String sql = """
                WITH HotelFilter AS (
                    SELECT CAST(? AS SIGNED) AS FilterID
                ),
                SelectedHotels AS (
                    SELECT h.HotelID
                    FROM hotel h
                    CROSS JOIN HotelFilter f
                    WHERE f.FilterID IS NULL OR h.HotelID = ?
                ),
                SelectedRooms AS (
                    SELECT r.*
                    FROM room r
                    JOIN SelectedHotels h
                        ON r.HotelID = h.HotelID
                ),
                SelectedReservations AS (
                    SELECT res.*
                    FROM reservation res
                    JOIN SelectedHotels h
                        ON res.HotelID = h.HotelID
                ),
                SelectedPayments AS (
                    SELECT p.*
                    FROM payment p
                    JOIN SelectedReservations res
                        ON p.ReservationID = res.ReservationID
                ),
                OccupiedRooms AS (
                    SELECT DISTINCT r.RoomID
                    FROM SelectedRooms r
                    JOIN reservation_room rr
                        ON r.RoomID = rr.RoomID
                    JOIN SelectedReservations res
                        ON rr.ReservationID = res.ReservationID
                    WHERE r.OperationalStatus = 'OPERATIONAL'
                      AND res.Status = 'CHECKED_IN'
                      AND res.HotelID = r.HotelID
                )
                SELECT
                    (
                        SELECT COUNT(*)
                        FROM SelectedHotels
                    ) AS TotalHotels,

                    (
                        SELECT COUNT(*)
                        FROM SelectedRooms
                    ) AS TotalRooms,

                    (
                        SELECT COUNT(*)
                        FROM SelectedRooms
                        WHERE OperationalStatus = 'OPERATIONAL'
                    ) AS OperationalRooms,

                    (
                        SELECT COUNT(*)
                        FROM OccupiedRooms
                    ) AS OccupiedRooms,

                    (
                        SELECT COUNT(*)
                        FROM SelectedRooms
                        WHERE OperationalStatus = 'OPERATIONAL'
                    ) - (
                        SELECT COUNT(*)
                        FROM OccupiedRooms
                    ) AS AvailableRooms,

                    CASE
                        WHEN (
                            SELECT FilterID FROM HotelFilter
                        ) IS NULL
                        THEN (
                            SELECT COUNT(*)
                            FROM guest
                        )
                        ELSE (
                            SELECT COUNT(DISTINCT GuestID)
                            FROM SelectedReservations
                        )
                    END AS TotalGuests,

                    (
                        SELECT COUNT(*)
                        FROM employee e
                        JOIN SelectedHotels h
                            ON e.HotelID = h.HotelID
                    ) AS TotalEmployees,

                    (
                        SELECT COUNT(*)
                        FROM SelectedReservations
                        WHERE Status IN ('CONFIRMED', 'CHECKED_IN')
                    ) AS ActiveReservations,

                    (
                        SELECT COUNT(*)
                        FROM SelectedReservations
                        WHERE CheckInDate = CURRENT_DATE
                          AND Status IN ('CONFIRMED', 'CHECKED_IN')
                    ) AS TodayCheckIns,

                    (
                        SELECT COUNT(*)
                        FROM SelectedReservations
                        WHERE CheckOutDate = CURRENT_DATE
                          AND Status IN ('CHECKED_IN', 'COMPLETED')
                    ) AS TodayCheckOuts,

                    (
                        SELECT COALESCE(SUM(Amount), 0)
                        FROM SelectedPayments
                    ) AS TotalRevenue,

                    (
                        SELECT COALESCE(SUM(Amount), 0)
                        FROM SelectedPayments
                        WHERE YEAR(PaymentDate) = YEAR(CURRENT_DATE)
                          AND MONTH(PaymentDate) = MONTH(CURRENT_DATE)
                    ) AS MonthlyRevenue
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            bindHotelFilter(statement, hotelId);

            try (ResultSet rs = statement.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException(
                            "Dashboard statistics were not returned.");
                }

                return new DashboardStatistics(
                        rs.getLong("TotalHotels"),
                        rs.getLong("TotalRooms"),
                        rs.getLong("OperationalRooms"),
                        rs.getLong("OccupiedRooms"),
                        rs.getLong("AvailableRooms"),
                        rs.getLong("TotalGuests"),
                        rs.getLong("TotalEmployees"),
                        rs.getLong("ActiveReservations"),
                        rs.getLong("TodayCheckIns"),
                        rs.getLong("TodayCheckOuts"),
                        rs.getBigDecimal("TotalRevenue"),
                        rs.getBigDecimal("MonthlyRevenue")
                );
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve dashboard statistics.", e);
        }
    }

    /**
     * Retrieves monthly revenue for the current month
     * and the previous eleven calendar months.
     *
     * @param hotelId the hotel identifier, or null for all hotels
     * @return monthly revenue records in chronological order
     * @throws DatabaseException if the retrieval fails
     */
    public List<MonthlyRevenue> findMonthlyRevenue(Integer hotelId) {

        String sql = """
                SELECT
                    YEAR(p.PaymentDate) AS RevenueYear,
                    MONTH(p.PaymentDate) AS RevenueMonth,
                    SUM(p.Amount) AS Revenue
                FROM payment p
                JOIN reservation res
                    ON p.ReservationID = res.ReservationID
                WHERE (? IS NULL OR res.HotelID = ?)
                  AND p.PaymentDate >= DATE_SUB(
                      CAST(DATE_FORMAT(
                          CURRENT_DATE, '%Y-%m-01'
                      ) AS DATE),
                      INTERVAL 11 MONTH
                  )
                  AND p.PaymentDate < DATE_ADD(
                      CAST(DATE_FORMAT(
                          CURRENT_DATE, '%Y-%m-01'
                      ) AS DATE),
                      INTERVAL 1 MONTH
                  )
                GROUP BY
                    YEAR(p.PaymentDate),
                    MONTH(p.PaymentDate)
                ORDER BY RevenueYear, RevenueMonth
                """;

        List<MonthlyRevenue> revenues = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            bindHotelFilter(statement, hotelId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    YearMonth month = YearMonth.of(
                            rs.getInt("RevenueYear"),
                            rs.getInt("RevenueMonth")
                    );

                    revenues.add(new MonthlyRevenue(
                            month,
                            rs.getBigDecimal("Revenue")
                    ));
                }

                return revenues;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve monthly revenue.", e);
        }
    }

    /**
     * Retrieves the number of reservations in each status.
     *
     * @param hotelId the hotel identifier, or null for all hotels
     * @return reservation status counts
     * @throws DatabaseException if the retrieval fails
     */
    public List<StatusCount> findReservationStatusCounts(Integer hotelId) {

        String sql = """
                SELECT
                    Status,
                    COUNT(*) AS RecordCount
                FROM reservation
                WHERE (? IS NULL OR HotelID = ?)
                GROUP BY Status
                ORDER BY Status
                """;

        return findStatusCounts(sql, hotelId);
    }

    /**
     * Retrieves the number of rooms in each operational status.
     *
     * @param hotelId the hotel identifier, or null for all hotels
     * @return room operational status counts
     * @throws DatabaseException if the retrieval fails
     */
    public List<StatusCount> findRoomStatusCounts(Integer hotelId) {

        String sql = """
                SELECT
                    OperationalStatus AS Status,
                    COUNT(*) AS RecordCount
                FROM room
                WHERE (? IS NULL OR HotelID = ?)
                GROUP BY OperationalStatus
                ORDER BY OperationalStatus
                """;

        return findStatusCounts(sql, hotelId);
    }

    /**
     * Retrieves individual hotel performance statistics.
     *
     * @param hotelId the hotel identifier, or null for all hotels
     * @return a list of hotel performance records
     * @throws DatabaseException if the retrieval fails
     */
    public List<HotelStatistics> findHotelStatistics(Integer hotelId) {

        String sql = """
                WITH SelectedHotels AS (
                    SELECT HotelID, Name
                    FROM hotel
                    WHERE (? IS NULL OR HotelID = ?)
                ),
                RoomStatistics AS (
                    SELECT
                        r.HotelID,
                        COUNT(*) AS TotalRooms,
                        SUM(
                            CASE
                                WHEN r.OperationalStatus = 'OPERATIONAL'
                                THEN 1
                                ELSE 0
                            END
                        ) AS OperationalRooms
                    FROM room r
                    JOIN SelectedHotels h
                        ON r.HotelID = h.HotelID
                    GROUP BY r.HotelID
                ),
                OccupancyStatistics AS (
                    SELECT
                        r.HotelID,
                        COUNT(DISTINCT r.RoomID) AS OccupiedRooms
                    FROM room r
                    JOIN SelectedHotels h
                        ON r.HotelID = h.HotelID
                    JOIN reservation_room rr
                        ON r.RoomID = rr.RoomID
                    JOIN reservation res
                        ON rr.ReservationID = res.ReservationID
                    WHERE r.OperationalStatus = 'OPERATIONAL'
                      AND res.Status = 'CHECKED_IN'
                      AND res.HotelID = r.HotelID
                    GROUP BY r.HotelID
                ),
                ReservationStatistics AS (
                    SELECT
                        res.HotelID,
                        COUNT(*) AS ActiveReservations
                    FROM reservation res
                    JOIN SelectedHotels h
                        ON res.HotelID = h.HotelID
                    WHERE res.Status IN ('CONFIRMED', 'CHECKED_IN')
                    GROUP BY res.HotelID
                ),
                RevenueStatistics AS (
                    SELECT
                        res.HotelID,
                        SUM(p.Amount) AS TotalRevenue
                    FROM payment p
                    JOIN reservation res
                        ON p.ReservationID = res.ReservationID
                    JOIN SelectedHotels h
                        ON res.HotelID = h.HotelID
                    GROUP BY res.HotelID
                )
                SELECT
                    h.HotelID,
                    h.Name AS HotelName,
                    COALESCE(r.TotalRooms, 0) AS TotalRooms,
                    COALESCE(r.OperationalRooms, 0) AS OperationalRooms,
                    COALESCE(o.OccupiedRooms, 0) AS OccupiedRooms,
                    COALESCE(
                        res.ActiveReservations, 0
                    ) AS ActiveReservations,
                    COALESCE(p.TotalRevenue, 0) AS TotalRevenue
                FROM SelectedHotels h
                LEFT JOIN RoomStatistics r
                    ON h.HotelID = r.HotelID
                LEFT JOIN OccupancyStatistics o
                    ON h.HotelID = o.HotelID
                LEFT JOIN ReservationStatistics res
                    ON h.HotelID = res.HotelID
                LEFT JOIN RevenueStatistics p
                    ON h.HotelID = p.HotelID
                ORDER BY h.HotelID
                """;

        List<HotelStatistics> statistics = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            bindHotelFilter(statement, hotelId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    statistics.add(new HotelStatistics(
                            rs.getInt("HotelID"),
                            rs.getString("HotelName"),
                            rs.getLong("TotalRooms"),
                            rs.getLong("OperationalRooms"),
                            rs.getLong("OccupiedRooms"),
                            rs.getLong("ActiveReservations"),
                            rs.getBigDecimal("TotalRevenue")
                    ));
                }

                return statistics;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve hotel statistics.", e);
        }
    }

    /**
     * Executes a status aggregation query.
     *
     * @param sql the SQL aggregation query
     * @param hotelId the optional hotel identifier
     * @return a list of status counts
     * @throws DatabaseException if the retrieval fails
     */
    private List<StatusCount> findStatusCounts(
            String sql,
            Integer hotelId) {

        List<StatusCount> counts = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            bindHotelFilter(statement, hotelId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    counts.add(new StatusCount(
                            rs.getString("Status"),
                            rs.getLong("RecordCount")
                    ));
                }

                return counts;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve status statistics.", e);
        }
    }

    /**
     * Binds the optional hotel filter to the first two
     * parameters of a prepared statement.
     *
     * @param statement the prepared statement
     * @param hotelId the hotel identifier, or null for all hotels
     * @throws SQLException if parameter binding fails
     */
    private void bindHotelFilter(
            PreparedStatement statement,
            Integer hotelId) throws SQLException {

        statement.setObject(1, hotelId, Types.INTEGER);
        statement.setObject(2, hotelId, Types.INTEGER);
    }
}