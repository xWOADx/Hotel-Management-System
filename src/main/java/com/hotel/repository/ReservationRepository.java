package com.hotel.repository;

import com.hotel.database.ConnectionFactory;
import com.hotel.dto.ReservationDetails;
import com.hotel.exception.DatabaseException;
import com.hotel.model.Reservation;
import com.hotel.model.ReservationStatus;
import com.hotel.model.PaymentMethod;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Provides database access operations for reservations.
 */
public class ReservationRepository {
    /**
     * Inserts a new reservation into the database.
     *
     * @param reservation the reservation to insert
     * @return the generated reservation ID
     * @throws DatabaseException if the insertion fails
     */
    public int insert (Reservation reservation) {
        String sql = """
                INSERT INTO reservation
                (GuestID, CheckInDate, CheckOutDate, Status,
                 HotelID, NumOfAdults, NumOfChildren)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, reservation.guestId());
            statement.setObject(2, reservation.checkInDate(), Types.DATE);
            statement.setObject(3, reservation.checkOutDate(), Types.DATE);
            statement.setString(4, reservation.status().name());
            statement.setInt(5, reservation.hotelId());
            statement.setInt(6, reservation.numOfAdults());
            statement.setInt(7, reservation.numOfChildren());

            statement.executeUpdate();

            try (ResultSet rs = statement.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }

                throw new SQLException(
                        "Reservation ID was not generated.");
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to insert reservation.", e);
        }
    }

    /**
     * Updates an existing reservation while preserving
     * its original creation date.
     *
     * @param reservation the updated reservation information
     * @return true if a record is affected
     * @throws DatabaseException if the update fails
     */
    public boolean update (Reservation reservation) {
        String sql = """
                UPDATE reservation
                SET GuestID = ?,
                    CheckInDate = ?,
                    CheckOutDate = ?,
                    Status = ?,
                    HotelID = ?,
                    NumOfAdults = ?,
                    NumOfChildren = ?
                WHERE ReservationID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservation.guestId());
            statement.setObject(2, reservation.checkInDate(), Types.DATE);
            statement.setObject(3, reservation.checkOutDate(), Types.DATE);
            statement.setString(4, reservation.status().name());
            statement.setInt(5, reservation.hotelId());
            statement.setInt(6, reservation.numOfAdults());
            statement.setInt(7, reservation.numOfChildren());
            statement.setInt(8, reservation.reservationId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to update reservation.", e);
        }
    }

    /**
     * Deletes a reservation by its unique identifier.
     *
     * @param reservationId the reservation identifier
     * @return true if the reservation is deleted
     * @throws DatabaseException if the deletion fails
     */
    public boolean delete (int reservationId) {
        String sql = """
                DELETE FROM reservation
                WHERE ReservationID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to delete reservation.", e);
        }
    }

    /**
     * Retrieves a reservation by its unique identifier.
     *
     * @param reservationId the reservation identifier
     * @return the matching reservation, if present
     * @throws DatabaseException if the retrieval fails
     */
    public Optional<Reservation> findById (int reservationId) {
        String sql = """
                SELECT *
                FROM reservation
                WHERE ReservationID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve reservation.", e);
        }
    }

    /**
     * Retrieves all reservations associated with a hotel.
     *
     * @param hotelId the hotel identifier
     * @return all reservations belonging to the hotel
     * @throws DatabaseException if the retrieval fails
     */
    public List<Reservation> findByHotelId (int hotelId) {
        String sql = """
                SELECT *
                FROM reservation
                WHERE HotelID = ?
                ORDER BY ReservationID
                """;

        List<Reservation> reservations = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, hotelId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    reservations.add(mapRow(rs));
                }

                return reservations;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve reservations for hotel.", e);
        }
    }

    /**
     * Retrieves all reservations associated with a guest.
     *
     * @param guestId the guest identifier
     * @return all reservations belonging to the guest
     * @throws DatabaseException if the retrieval fails
     */
    public List<Reservation> findByGuestId (int guestId) {
        String sql = """
                SELECT *
                FROM reservation
                WHERE GuestID = ?
                ORDER BY ReservationID
                """;

        List<Reservation> reservations = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, guestId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    reservations.add(mapRow(rs));
                }

                return reservations;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve reservations for guest.", e);
        }
    }

    /**
     * Retrieves all reservations associated with a room,
     * including historical reservations.
     *
     * @param roomId the room identifier
     * @return all reservations associated with the room
     * @throws DatabaseException if the retrieval fails
     */
    public List<Reservation> findByRoomId (int roomId) {
        String sql = """
            SELECT res.*
            FROM reservation res
            JOIN reservation_room rr
                ON res.ReservationID = rr.ReservationID
            WHERE rr.RoomID = ?
            ORDER BY res.ReservationID
            """;

        List<Reservation> reservations = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, roomId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    reservations.add(mapRow(rs));
                }

                return reservations;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve reservations for room.", e);
        }
    }

    /**
     * Retrieves all reservations from the database.
     *
     * @return a list of all reservations
     * @throws DatabaseException if the retrieval fails
     */
    public List<Reservation> findAll () {
        String sql = """
                SELECT *
                FROM reservation
                ORDER BY ReservationID
                """;

        List<Reservation> reservations = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                reservations.add(mapRow(rs));
            }

            return reservations;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve reservations.", e);
        }
    }

    /**
     * Searches reservations using optional hotel, guest,
     * status and overlapping date-range filters.
     *
     * @param hotelId the hotel identifier, or null
     * @param guestId the guest identifier, or null
     * @param status the reservation status, or null
     * @param fromDate the inclusive start date, or null
     * @param toDate the exclusive end date, or null
     * @return a list of matching reservations
     * @throws DatabaseException if the search fails
     */
    public List<Reservation> search (Integer hotelId, Integer guestId, ReservationStatus status, LocalDate fromDate, LocalDate toDate) {
        String sql = """
                SELECT *
                FROM reservation
                WHERE (? IS NULL OR HotelID = ?)
                  AND (? IS NULL OR GuestID = ?)
                  AND (? IS NULL OR Status = ?)
                  AND (? IS NULL OR CheckOutDate > ?)
                  AND (? IS NULL OR CheckInDate < ?)
                ORDER BY ReservationID
                """;

        List<Reservation> reservations = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, hotelId, Types.INTEGER);
            statement.setObject(2, hotelId, Types.INTEGER);

            statement.setObject(3, guestId, Types.INTEGER);
            statement.setObject(4, guestId, Types.INTEGER);

            String statusValue = status == null ? null : status.name();

            statement.setString(5, statusValue);
            statement.setString(6, statusValue);

            statement.setObject(7, fromDate, Types.DATE);
            statement.setObject(8, fromDate, Types.DATE);

            statement.setObject(9, toDate, Types.DATE);
            statement.setObject(10, toDate, Types.DATE);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    reservations.add(mapRow(rs));
                }

                return reservations;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to search reservations.", e);
        }
    }

    /**
     * Retrieves detailed reservation information, including
     * the guest, hotel, assigned rooms and optional payment.
     *
     * Each assigned room produces a separate result row.
     *
     * @param reservationId the reservation identifier
     * @return a list of detailed reservation records
     * @throws DatabaseException if the retrieval fails
     */
    public List<ReservationDetails> findDetails (int reservationId) {
        String sql = """
                SELECT
                    res.ReservationID,
                    CONCAT(g.FirstName, ' ', g.LastName) AS GuestName,
                    h.Name AS HotelName,
                    res.CheckInDate,
                    res.CheckOutDate,
                    res.Status,
                    r.RoomID,
                    r.RoomNumber,
                    rr.NightlyRate,
                    p.PaymentID,
                    p.Amount AS PaymentAmount,
                    p.PaymentMethod
                FROM reservation res
                JOIN guest g
                    ON res.GuestID = g.GuestID
                JOIN hotel h
                    ON res.HotelID = h.HotelID
                LEFT JOIN reservation_room rr
                    ON res.ReservationID = rr.ReservationID
                LEFT JOIN room r
                    ON rr.RoomID = r.RoomID
                LEFT JOIN payment p
                    ON res.ReservationID = p.ReservationID
                WHERE res.ReservationID = ?
                ORDER BY r.RoomID
                """;

        List<ReservationDetails> details = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    details.add(mapDetailsRow(rs));
                }

                return details;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve reservation details.", e);
        }
    }

    /**
     * Maps the current ResultSet row to a Reservation object.
     *
     * @param rs the ResultSet positioned at a valid row
     * @return the mapped reservation record
     * @throws SQLException if a column cannot be retrieved
     */
    private Reservation mapRow (ResultSet rs) throws SQLException {
        return new Reservation(rs.getInt("ReservationID"), rs.getInt("GuestID"), rs.getObject("CheckInDate", LocalDate.class), rs.getObject("CheckOutDate", LocalDate.class), ReservationStatus.valueOf(rs.getString("Status")), rs.getInt("HotelID"), rs.getObject("ReservationDate", LocalDateTime.class), rs.getInt("NumOfAdults"), rs.getInt("NumOfChildren"));
    }

    /**
     * Maps a joined ResultSet row to a ReservationDetails object.
     *
     * @param rs the ResultSet positioned at a valid row
     * @return the mapped reservation details
     * @throws SQLException if a column cannot be retrieved
     */
    private ReservationDetails mapDetailsRow (ResultSet rs) throws SQLException {
        String paymentMethod = rs.getString("PaymentMethod");
        return new ReservationDetails(rs.getInt("ReservationID"), rs.getString("GuestName"), rs.getString("HotelName"), rs.getObject("CheckInDate", LocalDate.class), rs.getObject("CheckOutDate", LocalDate.class), ReservationStatus.valueOf(rs.getString("Status")), rs.getObject("RoomID", Integer.class), rs.getString("RoomNumber"), rs.getBigDecimal("NightlyRate"), rs.getObject("PaymentID", Integer.class), rs.getBigDecimal("PaymentAmount"), paymentMethod == null ? null : PaymentMethod.valueOf(paymentMethod));
    }
}