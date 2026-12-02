package com.hotel.repository;

import com.hotel.database.ConnectionFactory;
import com.hotel.exception.DatabaseException;
import com.hotel.model.RoomType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Provides database access operations for room types.
 */
public class RoomTypeRepository {

    /**
     * Inserts a new room type into the database.
     *
     * @param roomType the room type to insert
     * @return the generated room type ID
     * @throws DatabaseException if the insertion fails
     */
    public int insert(RoomType roomType) {

        String sql = """
                INSERT INTO room_type
                (HotelID, TypeName, Description, MaxOccupancy, BasePrice)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, roomType.hotelId());
            statement.setString(2, roomType.typeName());
            statement.setString(3, roomType.description());
            statement.setInt(4, roomType.maxOccupancy());
            statement.setBigDecimal(5, roomType.basePrice());

            statement.executeUpdate();

            try (ResultSet rs = statement.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }

                throw new SQLException("Room type ID was not generated.");
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert room type.", e);
        }
    }

    /**
     * Retrieves a room type by its unique identifier.
     *
     * @param roomTypeId the room type identifier
     * @return the matching room type, if present
     * @throws DatabaseException if the retrieval fails
     */
    public Optional<RoomType> findById(int roomTypeId) {

        String sql = """
                SELECT *
                FROM room_type
                WHERE RoomTypeID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, roomTypeId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve room type.", e);
        }
    }

    /**
     * Retrieves all room types from the database.
     *
     * @return a list of all room types
     * @throws DatabaseException if the retrieval fails
     */
    public List<RoomType> findAll() {

        String sql = """
                SELECT *
                FROM room_type
                ORDER BY RoomTypeID
                """;

        List<RoomType> roomTypes = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                roomTypes.add(mapRow(rs));
            }

            return roomTypes;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve room types.", e);
        }
    }

    /**
     * Retrieves all room types associated with a hotel.
     *
     * @param hotelId the hotel identifier
     * @return all room types belonging to the hotel
     * @throws DatabaseException if the retrieval fails
     */
    public List<RoomType> findByHotelId(int hotelId) {

        String sql = """
                SELECT *
                FROM room_type
                WHERE HotelID = ?
                ORDER BY RoomTypeID
                """;

        List<RoomType> roomTypes = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, hotelId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    roomTypes.add(mapRow(rs));
                }

                return roomTypes;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve room types for hotel.", e);
        }
    }

    /**
     * Updates an existing room type.
     *
     * @param roomType the updated room type information
     * @return true if a record is affected
     * @throws DatabaseException if the update fails
     */
    public boolean update(RoomType roomType) {

        String sql = """
                UPDATE room_type
                SET HotelID = ?,
                    TypeName = ?,
                    Description = ?,
                    MaxOccupancy = ?,
                    BasePrice = ?
                WHERE RoomTypeID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, roomType.hotelId());
            statement.setString(2, roomType.typeName());
            statement.setString(3, roomType.description());
            statement.setInt(4, roomType.maxOccupancy());
            statement.setBigDecimal(5, roomType.basePrice());
            statement.setInt(6, roomType.roomTypeId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to update room type.", e);
        }
    }

    /**
     * Deletes a room type by its unique identifier.
     *
     * @param roomTypeId the room type identifier
     * @return true if the room type is deleted
     * @throws DatabaseException if the deletion fails
     */
    public boolean delete(int roomTypeId) {

        String sql = """
                DELETE FROM room_type
                WHERE RoomTypeID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, roomTypeId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete room type.", e);
        }
    }

    /**
     * Searches room types using optional hotel and name filters.
     *
     * @param hotelId the hotel identifier, or null to ignore the filter
     * @param typeName the room type name search term
     * @return a list of matching room types
     * @throws DatabaseException if the search fails
     */
    public List<RoomType> search(Integer hotelId, String typeName) {

        String sql = """
                SELECT *
                FROM room_type
                WHERE (? IS NULL OR HotelID = ?)
                  AND TypeName LIKE ?
                ORDER BY RoomTypeID
                """;

        List<RoomType> roomTypes = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, hotelId, Types.INTEGER);
            statement.setObject(2, hotelId, Types.INTEGER);
            statement.setString(3, "%" + typeName + "%");

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    roomTypes.add(mapRow(rs));
                }

                return roomTypes;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to search room types.", e);
        }
    }

    /**
     * Maps the current ResultSet row to a RoomType object.
     *
     * @param rs the ResultSet positioned at a valid row
     * @return the mapped room type record
     * @throws SQLException if a column cannot be retrieved
     */
    private RoomType mapRow(ResultSet rs) throws SQLException {

        return new RoomType(
                rs.getInt("RoomTypeID"),
                rs.getInt("HotelID"),
                rs.getString("TypeName"),
                rs.getString("Description"),
                rs.getInt("MaxOccupancy"),
                rs.getBigDecimal("BasePrice")
        );
    }
}