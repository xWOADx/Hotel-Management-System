package com.hotel.repository;

import com.hotel.database.ConnectionFactory;
import com.hotel.exception.DatabaseException;
import com.hotel.model.Payment;
import com.hotel.model.PaymentMethod;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Provides database access operations for payments.
 */
public class PaymentRepository {

    /**
     * Inserts a new payment into the database.
     *
     * @param payment the payment to insert
     * @return the generated payment ID
     * @throws DatabaseException if the insertion fails
     */
    public int insert(Payment payment) {

        String sql = """
                INSERT INTO payment
                (ReservationID, Amount, PaymentMethod)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, payment.reservationId());
            statement.setBigDecimal(2, payment.amount());
            statement.setString(3, payment.paymentMethod().name());

            statement.executeUpdate();

            try (ResultSet rs = statement.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }

                throw new SQLException(
                        "Payment ID was not generated.");
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to insert payment.", e);
        }
    }

    /**
     * Retrieves a payment by its unique identifier.
     *
     * @param paymentId the payment identifier
     * @return the matching payment, if present
     * @throws DatabaseException if the retrieval fails
     */
    public Optional<Payment> findById(int paymentId) {

        String sql = """
                SELECT *
                FROM payment
                WHERE PaymentID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, paymentId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve payment.", e);
        }
    }

    /**
     * Retrieves all payments from the database.
     *
     * @return a list of all payments
     * @throws DatabaseException if the retrieval fails
     */
    public List<Payment> findAll() {

        String sql = """
                SELECT *
                FROM payment
                ORDER BY PaymentID
                """;

        List<Payment> payments = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                payments.add(mapRow(rs));
            }

            return payments;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve payments.", e);
        }
    }

    /**
     * Retrieves the payment associated with a reservation.
     *
     * Each reservation can have at most one payment.
     *
     * @param reservationId the reservation identifier
     * @return the associated payment, if present
     * @throws DatabaseException if the retrieval fails
     */
    public Optional<Payment> findByReservationId(int reservationId) {

        String sql = """
                SELECT *
                FROM payment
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
                    "Failed to retrieve payment for reservation.", e);
        }
    }

    /**
     * Updates an existing payment while preserving
     * its original payment date.
     *
     * @param payment the updated payment information
     * @return true if a record is affected
     * @throws DatabaseException if the update fails
     */
    public boolean update(Payment payment) {

        String sql = """
                UPDATE payment
                SET ReservationID = ?,
                    Amount = ?,
                    PaymentMethod = ?
                WHERE PaymentID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, payment.reservationId());
            statement.setBigDecimal(2, payment.amount());
            statement.setString(3, payment.paymentMethod().name());
            statement.setInt(4, payment.paymentId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to update payment.", e);
        }
    }

    /**
     * Deletes a payment by its unique identifier.
     *
     * @param paymentId the payment identifier
     * @return true if the payment is deleted
     * @throws DatabaseException if the deletion fails
     */
    public boolean delete(int paymentId) {

        String sql = """
                DELETE FROM payment
                WHERE PaymentID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, paymentId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to delete payment.", e);
        }
    }

    /**
     * Maps the current ResultSet row to a Payment object.
     *
     * @param rs the ResultSet positioned at a valid row
     * @return the mapped payment record
     * @throws SQLException if a column cannot be retrieved
     */
    private Payment mapRow(ResultSet rs) throws SQLException {

        return new Payment(
                rs.getInt("PaymentID"),
                rs.getInt("ReservationID"),
                rs.getBigDecimal("Amount"),
                rs.getObject("PaymentDate", LocalDateTime.class),
                PaymentMethod.valueOf(
                        rs.getString("PaymentMethod"))
        );
    }
}