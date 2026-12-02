package com.hotel.repository;

import com.hotel.database.ConnectionFactory;
import com.hotel.exception.DatabaseException;
import com.hotel.model.Hotel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Provides database access operations for hotel records.
 */
public class HotelRepository {

    /**
     * Inserts a new hotel into the database.
     *
     * @param hotel the hotel to insert
     * @return the generated hotel ID
     * @throws DatabaseException if the insertion fails
     */
    public int insert(Hotel hotel) {

        String sql = """
                INSERT INTO hotel
                (Name, Country, Region, City, Street, StarRating)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, hotel.name());
            statement.setString(2, hotel.country());
            statement.setString(3, hotel.region());
            statement.setString(4, hotel.city());
            statement.setString(5, hotel.street());
            statement.setObject(6, hotel.starRating(), Types.TINYINT);

            statement.executeUpdate();

            try (ResultSet rs = statement.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }

                throw new SQLException("Hotel ID was not generated.");
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert hotel.", e);
        }
    }

    /**
     * Retrieves a hotel by its unique ID.
     *
     * @param hotelId the ID of the hotel
     * @return an Optional containing the hotel if found,
     *         or an empty Optional otherwise
     * @throws DatabaseException if the retrieval fails
     */
    public Optional<Hotel> findById(int hotelId) {

        String sql = """
                SELECT *
                FROM hotel
                WHERE HotelID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, hotelId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve hotel.", e);
        }
    }

    /**
     * Retrieves all hotels from the database.
     *
     * @return a list of all hotels, or an empty list if none exist
     * @throws DatabaseException if the retrieval fails
     */
    public List<Hotel> findAll() {

        String sql = """
                SELECT *
                FROM hotel
                ORDER BY HotelID
                """;

        List<Hotel> hotels = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                hotels.add(mapRow(rs));
            }

            return hotels;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve hotels.", e);
        }
    }

    /**
     * Updates an existing hotel's information.
     *
     * @param hotel the hotel containing the updated information
     * @return true if a row is affected, false otherwise
     * @throws DatabaseException if the update fails
     */
    public boolean update(Hotel hotel) {

        String sql = """
                UPDATE hotel
                SET Name = ?,
                    Country = ?,
                    Region = ?,
                    City = ?,
                    Street = ?,
                    StarRating = ?
                WHERE HotelID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, hotel.name());
            statement.setString(2, hotel.country());
            statement.setString(3, hotel.region());
            statement.setString(4, hotel.city());
            statement.setString(5, hotel.street());
            statement.setObject(6, hotel.starRating(), Types.TINYINT);
            statement.setInt(7, hotel.hotelId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to update hotel.", e);
        }
    }

    /**
     * Deletes a hotel by its unique ID.
     *
     * @param hotelId the ID of the hotel to delete
     * @return true if the hotel is deleted, false if not found
     * @throws DatabaseException if the deletion fails,
     *         including foreign key constraint violations
     */
    public boolean delete(int hotelId) {

        String sql = """
                DELETE FROM hotel
                WHERE HotelID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, hotelId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete hotel.", e);
        }
    }

    /**
     * Searches for hotels by name and city using partial matching.
     *
     * @param name the non-null hotel name search term,
     *             or an empty string to ignore this filter
     * @param city the non-null city search term,
     *             or an empty string to ignore this filter
     * @return a list of matching hotels
     * @throws DatabaseException if the search fails
     */
    public List<Hotel> search(String name, String city) {

        String sql = """
                SELECT *
                FROM hotel
                WHERE Name LIKE ?
                  AND City LIKE ?
                ORDER BY HotelID
                """;

        List<Hotel> hotels = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + name + "%");
            statement.setString(2, "%" + city + "%");

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    hotels.add(mapRow(rs));
                }

                return hotels;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to search hotels.", e);
        }
    }

    /**
     * Maps the current ResultSet row to a Hotel object.
     *
     * @param rs the ResultSet positioned at a valid hotel row
     * @return a Hotel object containing the retrieved data
     * @throws SQLException if a column cannot be retrieved
     */
    private Hotel mapRow(ResultSet rs) throws SQLException {

        return new Hotel(
                rs.getInt("HotelID"),
                rs.getString("Name"),
                rs.getString("Country"),
                rs.getString("Region"),
                rs.getString("City"),
                rs.getString("Street"),
                rs.getObject("StarRating", Integer.class)
        );
    }
}