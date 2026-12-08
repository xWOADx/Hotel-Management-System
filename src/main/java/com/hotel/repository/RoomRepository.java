package com.hotel.repository;

import com.hotel.database.ConnectionFactory;
import com.hotel.exception.DatabaseException;
import com.hotel.model.Room;
import com.hotel.model.OperationalStatus;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Provides database access operations for hotel rooms.
 */
public class RoomRepository {
    /**
     * Inserts a new room into the database.
     *
     * @param room the room to insert
     * @return the generated room ID
     * @throws DatabaseException if the insertion fails
     */
    public int insert (Room room) {
        String sql = """
                INSERT INTO room
                (HotelID, RoomNumber, Floor, RoomTypeID, OperationalStatus)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, room.hotelId());
            statement.setString(2, room.roomNumber());
            statement.setInt(3, room.floor());
            statement.setInt(4, room.roomTypeId());
            statement.setString(5, room.operationalStatus().name());

            statement.executeUpdate();

            try (ResultSet rs = statement.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }

                throw new SQLException("Room ID was not generated.");
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert room.", e);
        }
    }

    /**
     * Updates an existing room.
     *
     * @param room the updated room information
     * @return true if a record is affected
     * @throws DatabaseException if the update fails
     */
    public boolean update (Room room) {
        String sql = """
                UPDATE room
                SET HotelID = ?,
                    RoomNumber = ?,
                    Floor = ?,
                    RoomTypeID = ?,
                    OperationalStatus = ?
                WHERE RoomID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, room.hotelId());
            statement.setString(2, room.roomNumber());
            statement.setInt(3, room.floor());
            statement.setInt(4, room.roomTypeId());
            statement.setString(5, room.operationalStatus().name());
            statement.setInt(6, room.roomId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to update room.", e);
        }
    }
    /**
     * Deletes a room by its unique identifier.
     *
     * @param roomId the room identifier
     * @return true if the room is deleted
     * @throws DatabaseException if the deletion fails
     */
    public boolean delete (int roomId) {
        String sql = """
                DELETE FROM room
                WHERE RoomID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, roomId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete room.", e);
        }
    }

    /**
     * Retrieves a room by its unique identifier.
     *
     * @param roomId the room identifier
     * @return the matching room, if present
     * @throws DatabaseException if the retrieval fails
     */
    public Optional<Room> findById (int roomId) {
        String sql = """
                SELECT *
                FROM room
                WHERE RoomID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, roomId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve room.", e);
        }
    }

    /**
     * Retrieves all rooms from the database.
     *
     * @return a list of all rooms
     * @throws DatabaseException if the retrieval fails
     */
    public List<Room> findAll () {
        String sql = """
                SELECT *
                FROM room
                ORDER BY RoomID
                """;

        List<Room> rooms = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                rooms.add(mapRow(rs));
            }

            return rooms;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve rooms.", e);
        }
    }

    /**
     * Retrieves all rooms belonging to a hotel.
     *
     * @param hotelId the hotel identifier
     * @return all rooms associated with the hotel
     * @throws DatabaseException if the retrieval fails
     */
    public List<Room> findByHotelId (int hotelId) {
        String sql = """
                SELECT *
                FROM room
                WHERE HotelID = ?
                ORDER BY RoomID
                """;

        List<Room> rooms = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, hotelId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    rooms.add(mapRow(rs));
                }

                return rooms;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve rooms for hotel.", e);
        }
    }

    /**
     * Retrieves all rooms associated with a reservation.
     *
     * @param reservationId the reservation identifier
     * @return all rooms associated with the reservation
     * @throws DatabaseException if the retrieval fails
     */
    public List<Room> findByReservationId (int reservationId) {
        String sql = """
            SELECT r.*
            FROM room r
            JOIN reservation_room rr
                ON r.RoomID = rr.RoomID
            WHERE rr.ReservationID = ?
            ORDER BY r.RoomID
            """;

        List<Room> rooms = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    rooms.add(mapRow(rs));
                }

                return rooms;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve rooms for reservation.", e);
        }
    }

    /**
     * Retrieves all rooms associated with a room type.
     *
     * @param roomTypeId the room type identifier
     * @return all rooms belonging to the room type
     * @throws DatabaseException if the retrieval fails
     */
    public List<Room> findByRoomTypeId (int roomTypeId) {
        String sql = """
                SELECT *
                FROM room
                WHERE RoomTypeID = ?
                ORDER BY RoomID
                """;

        List<Room> rooms = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, roomTypeId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    rooms.add(mapRow(rs));
                }

                return rooms;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve rooms for room type.", e);
        }
    }

    /**
     * Searches rooms using optional filters.
     *
     * @param hotelId the hotel identifier, or null
     * @param roomNumber the room number search term
     * @param roomTypeId the room type identifier, or null
     * @param status the operational status, or null
     * @return a list of matching rooms
     * @throws DatabaseException if the search fails
     */
    public List<Room> search (Integer hotelId, String roomNumber, Integer roomTypeId, OperationalStatus status) {
        String sql = """
                SELECT *
                FROM room
                WHERE (? IS NULL OR HotelID = ?)
                  AND RoomNumber LIKE ?
                  AND (? IS NULL OR RoomTypeID = ?)
                  AND OperationalStatus LIKE ?
                ORDER BY RoomID
                """;

        List<Room> rooms = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, hotelId, Types.INTEGER);
            statement.setObject(2, hotelId, Types.INTEGER);

            statement.setString(3, "%" + roomNumber + "%");

            statement.setObject(4, roomTypeId, Types.INTEGER);
            statement.setObject(5, roomTypeId, Types.INTEGER);

            String statusValue = status == null ? null : status.name();

            statement.setString(6, status == null ? "%" : status.name());

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    rooms.add(mapRow(rs));
                }

                return rooms;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to search rooms.", e);
        }
    }

    /**
     * Retrieves operational rooms that have no overlapping
     * active reservations within the requested date range.
     *
     * @param hotelId the hotel identifier
     * @param checkInDate the requested check-in date
     * @param checkOutDate the requested check-out date
     * @return a list of available rooms
     * @throws DatabaseException if the retrieval fails
     */
    public List<Room> findAvailableRooms (int hotelId, LocalDate checkInDate, LocalDate checkOutDate) {
        String sql = """
                SELECT r.*
                FROM room AS r
                WHERE r.HotelID = ?
                  AND r.OperationalStatus = 'OPERATIONAL'
                  AND NOT EXISTS (
                      SELECT 1
                      FROM reservation_room AS rr
                      JOIN reservation AS res
                          ON rr.ReservationID = res.ReservationID
                      WHERE rr.RoomID = r.RoomID
                        AND res.Status IN ('CONFIRMED', 'CHECKED_IN')
                        AND res.CheckInDate < ?
                        AND res.CheckOutDate > ?
                  )
                ORDER BY r.RoomID
                """;

        List<Room> rooms = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, hotelId);
            statement.setObject(2, checkOutDate, Types.DATE);
            statement.setObject(3, checkInDate, Types.DATE);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    rooms.add(mapRow(rs));
                }

                return rooms;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve available rooms.", e);
        }
    }

    /**
     * Maps the current ResultSet row to a Room object.
     *
     * @param rs the ResultSet positioned at a valid row
     * @return the mapped room record
     * @throws SQLException if a column cannot be retrieved
     */
    private Room mapRow (ResultSet rs) throws SQLException {
        return new Room(rs.getInt("RoomID"), rs.getInt("HotelID"), rs.getString("RoomNumber"), rs.getInt("Floor"), rs.getInt("RoomTypeID"), OperationalStatus.valueOf(rs.getString("OperationalStatus")));
    }
}