package com.hotel.repository;

import com.hotel.database.ConnectionFactory;
import com.hotel.exception.DatabaseException;
import com.hotel.model.HotelPhone;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Provides database access operations for hotel phone numbers.
 */
public class HotelPhoneRepository {

    /**
     * Inserts a new hotel phone number.
     *
     * @param hotelPhone the hotel phone record
     * @return true if the record is inserted
     * @throws DatabaseException if the insertion fails
     */
    public boolean insert(HotelPhone hotelPhone) {

        String sql = """
                INSERT INTO hotel_phone (HotelID, PhoneNumber)
                VALUES (?, ?)
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, hotelPhone.hotelId());
            statement.setString(2, hotelPhone.phoneNumber());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert hotel phone number.", e);
        }
    }

    /**
     * Retrieves a hotel phone record by its composite primary key.
     *
     * @param hotelId the hotel identifier
     * @param phoneNumber the phone number
     * @return the matching record, if present
     * @throws DatabaseException if the retrieval fails
     */
    public Optional<HotelPhone> findById(int hotelId, String phoneNumber) {

        String sql = """
                SELECT *
                FROM hotel_phone
                WHERE HotelID = ?
                  AND PhoneNumber = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, hotelId);
            statement.setString(2, phoneNumber);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve hotel phone number.", e);
        }
    }

    /**
     * Retrieves all hotel phone records.
     *
     * @return a list of all hotel phone records
     * @throws DatabaseException if the retrieval fails
     */
    public List<HotelPhone> findAll() {

        String sql = """
                SELECT *
                FROM hotel_phone
                ORDER BY HotelID, PhoneNumber
                """;

        List<HotelPhone> phoneNumbers = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                phoneNumbers.add(mapRow(rs));
            }

            return phoneNumbers;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve hotel phone numbers.", e);
        }
    }

    /**
     * Retrieves all phone numbers associated with a hotel.
     *
     * @param hotelId the hotel identifier
     * @return all phone records belonging to the hotel
     * @throws DatabaseException if the retrieval fails
     */
    public List<HotelPhone> findByHotelId(int hotelId) {

        String sql = """
                SELECT *
                FROM hotel_phone
                WHERE HotelID = ?
                ORDER BY PhoneNumber
                """;

        List<HotelPhone> phoneNumbers = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, hotelId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    phoneNumbers.add(mapRow(rs));
                }

                return phoneNumbers;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve phone numbers for hotel.", e);
        }
    }

    /**
     * Updates an existing hotel phone number.
     *
     * @param hotelId the hotel identifier
     * @param oldPhoneNumber the existing phone number
     * @param newPhoneNumber the replacement phone number
     * @return true if a record is affected
     * @throws DatabaseException if the update fails
     */
    public boolean update(
            int hotelId,
            String oldPhoneNumber,
            String newPhoneNumber) {

        String sql = """
                UPDATE hotel_phone
                SET PhoneNumber = ?
                WHERE HotelID = ?
                  AND PhoneNumber = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, newPhoneNumber);
            statement.setInt(2, hotelId);
            statement.setString(3, oldPhoneNumber);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to update hotel phone number.", e);
        }
    }

    /**
     * Deletes a hotel phone record by its composite primary key.
     *
     * @param hotelId the hotel identifier
     * @param phoneNumber the phone number to delete
     * @return true if the record is deleted
     * @throws DatabaseException if the deletion fails
     */
    public boolean delete(int hotelId, String phoneNumber) {

        String sql = """
                DELETE FROM hotel_phone
                WHERE HotelID = ?
                  AND PhoneNumber = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, hotelId);
            statement.setString(2, phoneNumber);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete hotel phone number.", e);
        }
    }

    /**
     * Maps the current ResultSet row to a HotelPhone object.
     *
     * @param rs the ResultSet positioned at a valid row
     * @return the mapped hotel phone record
     * @throws SQLException if a column cannot be retrieved
     */
    private HotelPhone mapRow(ResultSet rs) throws SQLException {

        return new HotelPhone(
                rs.getInt("HotelID"),
                rs.getString("PhoneNumber")
        );
    }
}