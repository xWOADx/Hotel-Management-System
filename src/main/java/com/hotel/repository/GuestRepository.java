package com.hotel.repository;

import com.hotel.database.ConnectionFactory;
import com.hotel.exception.DatabaseException;
import com.hotel.model.Guest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Provides database access operations for guests.
 */
public class GuestRepository {

    /**
     * Inserts a new guest into the database.
     *
     * @param guest the guest to insert
     * @return the generated guest ID
     * @throws DatabaseException if the insertion fails
     */
    public int insert(Guest guest) {

        String sql = """
                INSERT INTO guest
                (FirstName, LastName, Email, PhoneNumber, IDNumber)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, guest.firstName());
            statement.setString(2, guest.lastName());
            statement.setString(3, guest.email());
            statement.setString(4, guest.phoneNumber());
            statement.setString(5, guest.idNumber());

            statement.executeUpdate();

            try (ResultSet rs = statement.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }

                throw new SQLException("Guest ID was not generated.");
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert guest.", e);
        }
    }

    /**
     * Retrieves a guest by their unique identifier.
     *
     * @param guestId the guest identifier
     * @return the matching guest, if present
     * @throws DatabaseException if the retrieval fails
     */
    public Optional<Guest> findById(int guestId) {

        String sql = """
                SELECT *
                FROM guest
                WHERE GuestID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, guestId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve guest.", e);
        }
    }

    /**
     * Retrieves all guests from the database.
     *
     * @return a list of all guests
     * @throws DatabaseException if the retrieval fails
     */
    public List<Guest> findAll() {

        String sql = """
                SELECT *
                FROM guest
                ORDER BY GuestID
                """;

        List<Guest> guests = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                guests.add(mapRow(rs));
            }

            return guests;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve guests.", e);
        }
    }

    /**
     * Updates an existing guest's information.
     *
     * @param guest the updated guest information
     * @return true if a record is affected
     * @throws DatabaseException if the update fails
     */
    public boolean update(Guest guest) {

        String sql = """
                UPDATE guest
                SET FirstName = ?,
                    LastName = ?,
                    Email = ?,
                    PhoneNumber = ?,
                    IDNumber = ?
                WHERE GuestID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, guest.firstName());
            statement.setString(2, guest.lastName());
            statement.setString(3, guest.email());
            statement.setString(4, guest.phoneNumber());
            statement.setString(5, guest.idNumber());
            statement.setInt(6, guest.guestId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to update guest.", e);
        }
    }

    /**
     * Deletes a guest by their unique identifier.
     *
     * @param guestId the guest identifier
     * @return true if the guest is deleted
     * @throws DatabaseException if the deletion fails
     */
    public boolean delete(int guestId) {

        String sql = """
                DELETE FROM guest
                WHERE GuestID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, guestId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete guest.", e);
        }
    }

    /**
     * Searches guests by first name, last name,
     * full name and identity number.
     *
     * @param name the guest name search term
     * @param idNumber the identity number search term
     * @return a list of matching guests
     * @throws DatabaseException if the search fails
     */
    public List<Guest> search(String name, String idNumber) {

        String sql = """
                SELECT *
                FROM guest
                WHERE (
                    FirstName LIKE ?
                    OR LastName LIKE ?
                    OR CONCAT(FirstName, ' ', LastName) LIKE ?
                )
                AND IDNumber LIKE ?
                ORDER BY GuestID
                """;

        List<Guest> guests = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            String namePattern = "%" + name + "%";

            statement.setString(1, namePattern);
            statement.setString(2, namePattern);
            statement.setString(3, namePattern);
            statement.setString(4, "%" + idNumber + "%");

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    guests.add(mapRow(rs));
                }

                return guests;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to search guests.", e);
        }
    }

    /**
     * Maps the current ResultSet row to a Guest object.
     *
     * @param rs the ResultSet positioned at a valid row
     * @return the mapped guest record
     * @throws SQLException if a column cannot be retrieved
     */
    private Guest mapRow(ResultSet rs) throws SQLException {

        return new Guest(
                rs.getInt("GuestID"),
                rs.getString("FirstName"),
                rs.getString("LastName"),
                rs.getString("Email"),
                rs.getString("PhoneNumber"),
                rs.getString("IDNumber")
        );
    }
}