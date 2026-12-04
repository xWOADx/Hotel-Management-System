package com.hotel.repository;

import com.hotel.database.ConnectionFactory;
import com.hotel.dto.DashboardStatistics;
import com.hotel.dto.HotelStatistics;
import com.hotel.dto.MonthlyRevenue;
import com.hotel.dto.StatusCount;
import com.hotel.exception.DatabaseException;

import java.math.BigDecimal;
import java.sql.*;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides operational and financial statistics
 * for the application dashboard.
 */
public class StatisticsRepository {

    // ---------------------------------------------- Public Methods
    /**
     * Retrieves the main dashboard statistics.
     *
     * @param hotelId the hotel ID, or null for all hotels
     * @return the aggregated dashboard statistics
     * @throws DatabaseException if the retrieval fails
     */
    public DashboardStatistics findDashboardStatistics (Integer hotelId) {
        try (Connection connection = ConnectionFactory.getConnection()) {

            long totalHotels = hotelId == null ? countHotels(connection) : 1;
            long totalRooms = countRooms(connection, hotelId);
            long operationalRooms = countOperationalRooms(connection, hotelId);
            long occupiedRooms = countOccupiedRooms(connection, hotelId);
            long availableRooms = operationalRooms - occupiedRooms;
            long totalGuests = countGuests(connection, hotelId);
            long totalEmployees = countEmployees(connection, hotelId);
            long activeReservations = countActiveReservations(connection, hotelId);
            long todayCheckIns = countTodayCheckIns(connection, hotelId);
            long todayCheckOuts = countTodayCheckOuts(connection, hotelId);
            BigDecimal totalRevenue = calculateTotalRevenue(connection, hotelId);
            BigDecimal monthlyRevenue = calculateMonthlyRevenue(connection, hotelId);

            return new DashboardStatistics(totalHotels, totalRooms, operationalRooms, occupiedRooms, availableRooms, totalGuests, totalEmployees, activeReservations, todayCheckIns, todayCheckOuts, totalRevenue, monthlyRevenue);

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve dashboard statistics.", e);
        }
    }

    /**
     * Retrieves monthly revenue for the current month
     * and the previous eleven calendar months.
     *
     * @param hotelId the hotel ID, or null for all hotels
     * @return monthly revenue records in chronological order
     * @throws DatabaseException if the retrieval fails
     */
    public List<MonthlyRevenue> findMonthlyRevenue (Integer hotelId) {

        String sql = """
                SELECT YEAR(p.PaymentDate) AS RevenueYear,
                       MONTH(p.PaymentDate) AS RevenueMonth,
                       SUM(p.Amount) AS Revenue
                FROM payment p
                JOIN reservation res
                    ON p.ReservationID = res.ReservationID
                WHERE (? IS NULL OR res.HotelID = ?)
                  AND p.PaymentDate >= DATE_SUB(
                      DATE_FORMAT(CURRENT_DATE, '%Y-%m-01'),
                      INTERVAL 11 MONTH
                  )
                  AND p.PaymentDate < DATE_ADD(
                      DATE_FORMAT(CURRENT_DATE, '%Y-%m-01'),
                      INTERVAL 1 MONTH
                  )
                GROUP BY YEAR(p.PaymentDate), MONTH(p.PaymentDate)
                ORDER BY RevenueYear, RevenueMonth
                """;

        List<MonthlyRevenue> revenues = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            bindParameters(statement, hotelId, hotelId);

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
     * @param hotelId the hotel ID, or null for all hotels
     * @return reservation status counts
     * @throws DatabaseException if the retrieval fails
     */
    public List<StatusCount> findReservationStatusCounts (Integer hotelId) {

        String sql = """
                SELECT Status, COUNT(*) AS RecordCount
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
     * @param hotelId the hotel ID, or null for all hotels
     * @return room operational status counts
     * @throws DatabaseException if the retrieval fails
     */
    public List<StatusCount> findRoomStatusCounts (Integer hotelId) {

        String sql = """
                SELECT OperationalStatus AS Status,
                       COUNT(*) AS RecordCount
                FROM room
                WHERE (? IS NULL OR HotelID = ?)
                GROUP BY OperationalStatus
                ORDER BY OperationalStatus
                """;

        return findStatusCounts(sql, hotelId);
    }

    /**
     * Retrieves individual performance statistics for hotels.
     *
     * @param hotelId the hotel ID, or null for all hotels
     * @return hotel performance statistics
     * @throws DatabaseException if the retrieval fails
     */
    public List<HotelStatistics> findHotelStatistics (Integer hotelId) {

        String sql = """
                SELECT HotelID, Name
                FROM hotel
                WHERE (? IS NULL OR HotelID = ?)
                ORDER BY HotelID
                """;

        List<HotelSummary> hotels = new ArrayList<>();
        List<HotelStatistics> statistics = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection()) {

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                bindParameters(statement, hotelId, hotelId);

                try (ResultSet rs = statement.executeQuery()) {

                    while (rs.next()) {

                        hotels.add(new HotelSummary(
                                rs.getInt("HotelID"),
                                rs.getString("Name")
                        ));
                    }
                }
            }

            for (HotelSummary hotel : hotels) {

                int id = hotel.id();

                statistics.add(new HotelStatistics(
                        id,
                        hotel.name(),
                        countRooms(connection, id),
                        countOperationalRooms(connection, id),
                        countOccupiedRooms(connection, id),
                        countActiveReservations(connection, id),
                        calculateTotalRevenue(connection, id)
                ));
            }

            return statistics;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve hotel statistics.", e);
        }
    }

    // ---------------------------------------------- Count Queries

    /**
     * Counts all registered hotels.
     *
     * @param connection the existing database connection
     * @return the total number of hotels
     * @throws SQLException if the query fails
     */
    private long countHotels (Connection connection) throws SQLException {
        String sql = "SELECT COUNT(*) FROM hotel";
        return executeCount(connection, sql);
    }

    /**
     * Counts rooms belonging to the selected hotels.
     *
     * @param connection the existing database connection
     * @param hotelId the hotel ID, or null for all hotels
     * @return the total number of rooms
     * @throws SQLException if the query fails
     */
    private long countRooms (Connection connection, Integer hotelId) throws SQLException {
        String sql = """
                SELECT COUNT(*)
                FROM room
                WHERE (? IS NULL OR HotelID = ?)
                """;

        return executeCount(connection, sql, hotelId, hotelId);
    }

    /**
     * Counts rooms with operational status.
     *
     * @param connection the existing database connection
     * @param hotelId the hotel ID, or null for all hotels
     * @return the number of operational rooms
     * @throws SQLException if the query fails
     */
    private long countOperationalRooms (Connection connection, Integer hotelId) throws SQLException {
        String sql = """
                SELECT COUNT(*)
                FROM room
                WHERE (? IS NULL OR HotelID = ?)
                  AND OperationalStatus = 'OPERATIONAL'
                """;

        return executeCount(connection, sql, hotelId, hotelId);
    }

    /**
     * Counts distinct operational rooms assigned
     * to checked-in reservations.
     *
     * @param connection the existing database connection
     * @param hotelId the hotel ID, or null for all hotels
     * @return the number of occupied operational rooms
     * @throws SQLException if the query fails
     */
    private long countOccupiedRooms (Connection connection, Integer hotelId) throws SQLException {
        String sql = """
                SELECT COUNT(DISTINCT r.RoomID)
                FROM room r
                JOIN reservation_room rr
                     ON r.RoomID = rr.RoomID
                JOIN reservation res
                     ON rr.ReservationID = res.ReservationID
                WHERE (? IS NULL OR r.HotelID = ?)
                AND r.OperationalStatus = 'OPERATIONAL'
                AND res.Status = 'CHECKED_IN'
        """;

        return executeCount(connection, sql, hotelId, hotelId);
    }

    /**
     * Counts all registered guests when no hotel is selected,
     * or distinct guests who have reservations at a specific hotel.
     *
     * @param connection the existing database connection
     * @param hotelId the hotel ID, or null for all hotels
     * @return the number of guests
     * @throws SQLException if the query fails
     */
    private long countGuests (Connection connection, Integer hotelId) throws SQLException {
        if (hotelId == null) {
            String sql = "SELECT COUNT(*) FROM guest";
            return executeCount(connection, sql);
        }

        String sql = """
                SELECT COUNT(DISTINCT GuestID)
                FROM reservation
                WHERE HotelID = ?
                """;

        return executeCount(connection, sql, hotelId);
    }

    /**
     * Counts employees belonging to the selected hotels.
     *
     * @param connection the existing database connection
     * @param hotelId the hotel ID, or null for all hotels
     * @return the number of employees
     * @throws SQLException if the query fails
     */
    private long countEmployees (Connection connection, Integer hotelId) throws SQLException {
        String sql = """
                SELECT COUNT(*)
                FROM employee
                WHERE (? IS NULL OR HotelID = ?)
                """;

        return executeCount(connection, sql, hotelId, hotelId);
    }

    /**
     * Counts confirmed and checked-in reservations.
     *
     * @param connection the existing database connection
     * @param hotelId the hotel ID, or null for all hotels
     * @return the number of active reservations
     * @throws SQLException if the query fails
     */
    private long countActiveReservations (Connection connection, Integer hotelId) throws SQLException {
        String sql = """
                SELECT COUNT(*)
                FROM reservation
                WHERE (? IS NULL OR HotelID = ?)
                  AND Status IN ('CONFIRMED', 'CHECKED_IN')
                """;

        return executeCount(connection, sql, hotelId, hotelId);
    }

    /**
     * Counts confirmed and checked-in reservations
     * scheduled to arrive today.
     *
     * @param connection the existing database connection
     * @param hotelId the hotel ID, or null for all hotels
     * @return the number of today's check-ins
     * @throws SQLException if the query fails
     */
    private long countTodayCheckIns (Connection connection, Integer hotelId) throws SQLException {
        String sql = """
                SELECT COUNT(*)
                FROM reservation
                WHERE (? IS NULL OR HotelID = ?)
                  AND CheckInDate = CURRENT_DATE
                  AND Status IN ('CONFIRMED', 'CHECKED_IN')
                """;

        return executeCount(connection, sql, hotelId, hotelId);
    }

    /**
     * Counts checked-in and completed reservations
     * scheduled to depart today.
     *
     * @param connection the existing database connection
     * @param hotelId the hotel ID, or null for all hotels
     * @return the number of today's check-outs
     * @throws SQLException if the query fails
     */
    private long countTodayCheckOuts (Connection connection, Integer hotelId) throws SQLException {
        String sql = """
                SELECT COUNT(*)
                FROM reservation
                WHERE (? IS NULL OR HotelID = ?)
                  AND CheckOutDate = CURRENT_DATE
                  AND Status IN ('CHECKED_IN', 'COMPLETED')
                """;

        return executeCount(connection, sql, hotelId, hotelId);
    }

    // ---------------------------------------------- Revenue Queries

    /**
     * Calculates the total amount of recorded payments.
     *
     * @param connection the existing database connection
     * @param hotelId the hotel ID, or null for all hotels
     * @return the total revenue
     * @throws SQLException if the query fails
     */
    private BigDecimal calculateTotalRevenue (Connection connection, Integer hotelId) throws SQLException {
        String sql = """
                SELECT COALESCE(SUM(p.Amount), 0)
                FROM payment p
                JOIN reservation res
                    ON p.ReservationID = res.ReservationID
                WHERE (? IS NULL OR res.HotelID = ?)
                """;

        return executeRevenue(connection, sql, hotelId, hotelId);
    }

    /**
     * Calculates the total amount of payments recorded
     * during the current calendar month.
     *
     * @param connection the existing database connection
     * @param hotelId the hotel ID, or null for all hotels
     * @return the current month's revenue
     * @throws SQLException if the query fails
     */
    private BigDecimal calculateMonthlyRevenue (Connection connection, Integer hotelId) throws SQLException {
        String sql = """
                SELECT COALESCE(SUM(p.Amount), 0)
                FROM payment p
                JOIN reservation res
                    ON p.ReservationID = res.ReservationID
                WHERE (? IS NULL OR res.HotelID = ?)
                  AND YEAR(p.PaymentDate) = YEAR(CURRENT_DATE)
                  AND MONTH(p.PaymentDate) = MONTH(CURRENT_DATE)
                """;

        return executeRevenue(connection, sql, hotelId, hotelId);
    }

    // ---------------------------------------------- JDBC Helpers

    /**
     * Executes an aggregate query returning a single count.
     *
     * @param connection the existing database connection
     * @param sql the SQL query
     * @param parameters the optional SQL parameter values
     * @return the calculated count
     * @throws SQLException if the query fails
     */
    private long executeCount (Connection connection, String sql, Integer... parameters) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bindParameters(statement, parameters);

            try (ResultSet rs = statement.executeQuery()) {
                rs.next();

                return rs.getLong(1);
            }
        }
    }

    /**
     * Executes an aggregate query returning a monetary value.
     *
     * @param connection the existing database connection
     * @param sql the SQL query
     * @param parameters the optional SQL parameter values
     * @return the calculated revenue
     * @throws SQLException if the query fails
     */
    private BigDecimal executeRevenue (Connection connection, String sql, Integer... parameters) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bindParameters(statement, parameters);

            try (ResultSet rs = statement.executeQuery()) {
                rs.next();

                return rs.getBigDecimal(1);
            }
        }
    }

    /**
     * Executes a grouped status aggregation query.
     *
     * @param sql the SQL aggregation query
     * @param hotelId the hotel ID, or null for all hotels
     * @return the status counts
     * @throws DatabaseException if the retrieval fails
     */
    private List<StatusCount> findStatusCounts (String sql, Integer hotelId) {
        List<StatusCount> counts = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindParameters(statement, hotelId, hotelId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    counts.add(new StatusCount(rs.getString("Status"), rs.getLong("RecordCount")));
                }

                return counts;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve status statistics.", e);
        }
    }

    /**
     * Binds integer parameters to a prepared statement
     * in their corresponding order.
     *
     * @param statement the prepared statement
     * @param parameters the parameter values, including null values
     * @throws SQLException if parameter binding fails
     */
    private void bindParameters (PreparedStatement statement, Integer... parameters) throws SQLException {
        for (int i = 0; i < parameters.length; i++) {
            statement.setObject(i + 1, parameters[i], Types.INTEGER);
        }
    }

    // ---------------------------------------------- Internal Record

    /**
     * Stores basic hotel information while retrieving
     * individual hotel statistics.
     *
     * @param id the hotel ID
     * @param name the hotel name
     */
    private record HotelSummary(int id, String name) { }
}