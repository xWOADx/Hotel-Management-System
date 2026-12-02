package com.hotel.repository;

import com.hotel.database.ConnectionFactory;
import com.hotel.exception.DatabaseException;
import com.hotel.model.ReservationRoom;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Provides database access operations for reservation-room associations.
 */
public class ReservationRoomRepository {

    /**
     * Assigns a room to a reservation.
     *
     * @param assignment the reservation-room association
     * @return true if the association is inserted
     * @throws DatabaseException if the insertion fails
     */
    public boolean insert(ReservationRoom assignment) {

        String sql = """
                INSERT INTO reservation_room
                (ReservationID, RoomID, NightlyRate)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, assignment.reservationId());
            statement.setInt(2, assignment.roomId());
            statement.setBigDecimal(3, assignment.nightlyRate());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to insert reservation-room assignment.", e);
        }
    }

    /**
     * Retrieves an association by its composite primary key.
     *
     * @param reservationId the reservation identifier
     * @param roomId the room identifier
     * @return the matching association, if present
     * @throws DatabaseException if the retrieval fails
     */
    public Optional<ReservationRoom> findById(
            int reservationId,
            int roomId) {

        String sql = """
                SELECT *
                FROM reservation_room
                WHERE ReservationID = ?
                  AND RoomID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);
            statement.setInt(2, roomId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve reservation-room assignment.", e);
        }
    }

    /**
     * Retrieves all reservation-room associations.
     *
     * @return a list of all associations
     * @throws DatabaseException if the retrieval fails
     */
    public List<ReservationRoom> findAll() {

        String sql = """
                SELECT *
                FROM reservation_room
                ORDER BY ReservationID, RoomID
                """;

        List<ReservationRoom> assignments = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                assignments.add(mapRow(rs));
            }

            return assignments;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve reservation-room assignments.", e);
        }
    }

    /**
     * Retrieves all room assignments belonging to a reservation.
     *
     * @param reservationId the reservation identifier
     * @return all room assignments associated with the reservation
     * @throws DatabaseException if the retrieval fails
     */
    public List<ReservationRoom> findByReservationId(int reservationId) {

        String sql = """
                SELECT *
                FROM reservation_room
                WHERE ReservationID = ?
                ORDER BY RoomID
                """;

        List<ReservationRoom> assignments = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    assignments.add(mapRow(rs));
                }

                return assignments;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve room assignments for reservation.", e);
        }
    }

    /**
     * Retrieves all reservation assignments associated with a room.
     *
     * @param roomId the room identifier
     * @return all reservation assignments belonging to the room
     * @throws DatabaseException if the retrieval fails
     */
    public List<ReservationRoom> findByRoomId(int roomId) {

        String sql = """
                SELECT *
                FROM reservation_room
                WHERE RoomID = ?
                ORDER BY ReservationID
                """;

        List<ReservationRoom> assignments = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, roomId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    assignments.add(mapRow(rs));
                }

                return assignments;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve reservation assignments for room.", e);
        }
    }

    /**
     * Updates the nightly rate of an existing room assignment.
     *
     * @param assignment the updated association
     * @return true if a record is affected
     * @throws DatabaseException if the update fails
     */
    public boolean update(ReservationRoom assignment) {

        String sql = """
                UPDATE reservation_room
                SET NightlyRate = ?
                WHERE ReservationID = ?
                  AND RoomID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBigDecimal(1, assignment.nightlyRate());
            statement.setInt(2, assignment.reservationId());
            statement.setInt(3, assignment.roomId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to update reservation-room assignment.", e);
        }
    }

    /**
     * Removes a room assignment from a reservation.
     *
     * @param reservationId the reservation identifier
     * @param roomId the room identifier
     * @return true if the association is deleted
     * @throws DatabaseException if the deletion fails
     */
    public boolean delete(int reservationId, int roomId) {

        String sql = """
                DELETE FROM reservation_room
                WHERE ReservationID = ?
                  AND RoomID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);
            statement.setInt(2, roomId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to delete reservation-room assignment.", e);
        }
    }

    /**
     * Checks whether a room has an overlapping active reservation.
     *
     * The specified reservation is excluded from conflict detection
     * to allow modifications to an existing reservation.
     *
     * @param roomId the room identifier
     * @param reservationId the reservation to exclude, or 0 for a new reservation
     * @param checkInDate the requested check-in date
     * @param checkOutDate the requested check-out date
     * @return true if an overlapping active reservation exists
     * @throws DatabaseException if the conflict check fails
     */
    public boolean hasConflict(
            int roomId,
            int reservationId,
            LocalDate checkInDate,
            LocalDate checkOutDate) {

        String sql = """
                SELECT 1
                FROM reservation_room rr
                JOIN reservation res
                    ON rr.ReservationID = res.ReservationID
                WHERE rr.RoomID = ?
                  AND res.ReservationID <> ?
                  AND res.Status IN ('CONFIRMED', 'CHECKED_IN')
                  AND res.CheckInDate < ?
                  AND res.CheckOutDate > ?
                LIMIT 1
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, roomId);
            statement.setInt(2, reservationId);
            statement.setObject(3, checkOutDate, Types.DATE);
            statement.setObject(4, checkInDate, Types.DATE);

            try (ResultSet rs = statement.executeQuery()) {

                return rs.next();
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to check reservation-room conflict.", e);
        }
    }

    /**
     * Maps the current ResultSet row to a ReservationRoom object.
     *
     * @param rs the ResultSet positioned at a valid row
     * @return the mapped reservation-room association
     * @throws SQLException if a column cannot be retrieved
     */
    private ReservationRoom mapRow(ResultSet rs) throws SQLException {

        return new ReservationRoom(
                rs.getInt("ReservationID"),
                rs.getInt("RoomID"),
                rs.getBigDecimal("NightlyRate")
        );
    }
}