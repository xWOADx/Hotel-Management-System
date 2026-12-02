package com.hotel.service;

import com.hotel.exception.ValidationException;
import com.hotel.model.Payment;
import com.hotel.model.Reservation;
import com.hotel.repository.PaymentRepository;
import com.hotel.repository.ReservationRepository;
import com.hotel.util.ValidationUtils;

import java.util.List;
import java.util.Optional;

/**
 * Provides payment management services, including validation,
 * payment retrieval and reservation relationship management.
 */
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ReservationRepository reservationRepository;

    /**
     * Constructs the payment service with its required repositories.
     *
     * @param paymentRepository the payment repository
     * @param reservationRepository the reservation repository
     */
    public PaymentService(
            PaymentRepository paymentRepository,
            ReservationRepository reservationRepository) {

        this.paymentRepository = paymentRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * Records a new payment for an existing reservation.
     *
     * @param payment the payment to record
     * @return the generated payment ID
     * @throws ValidationException if the payment is invalid
     *         or the reservation already has a payment
     */
    public int create(Payment payment) {

        validatePayment(payment);

        requireReservationExists(payment.reservationId());

        if (paymentRepository.findByReservationId(
                payment.reservationId()).isPresent()) {

            throw new ValidationException(
                    "This reservation already has a payment.");
        }

        return paymentRepository.insert(payment);
    }

    /**
     * Retrieves a payment by its unique ID.
     *
     * @param paymentId the ID of the payment
     * @return an Optional containing the payment if found
     */
    public Optional<Payment> findById(int paymentId) {

        ValidationUtils.requirePositiveId(
                paymentId, "Payment ID");

        return paymentRepository.findById(paymentId);
    }

    /**
     * Retrieves all recorded payments.
     *
     * @return a list of all payments
     */
    public List<Payment> findAll() {

        return paymentRepository.findAll();
    }

    /**
     * Retrieves the payment associated with a reservation.
     *
     * @param reservationId the ID of the reservation
     * @return an Optional containing the associated payment
     */
    public Optional<Payment> findByReservationId(
            int reservationId) {

        ValidationUtils.requirePositiveId(
                reservationId, "Reservation ID");

        return paymentRepository.findByReservationId(
                reservationId);
    }

    /**
     * Updates an existing payment while preserving
     * its original reservation association and payment date.
     *
     * @param payment the payment containing updated information
     * @return true if a row is affected, false if not found
     * @throws ValidationException if the payment is invalid
     *         or its reservation association is changed
     */
    public boolean update(Payment payment) {

        validatePayment(payment);

        ValidationUtils.requirePositiveId(
                payment.paymentId(), "Payment ID");

        Optional<Payment> result =
                paymentRepository.findById(payment.paymentId());

        if (result.isEmpty()) {
            return false;
        }

        Payment existing = result.get();

        if (existing.reservationId()
                != payment.reservationId()) {

            throw new ValidationException(
                    "Cannot change the reservation "
                            + "associated with an existing payment.");
        }

        Payment updated = new Payment(
                existing.paymentId(),
                existing.reservationId(),
                payment.amount(),
                existing.paymentDate(),
                payment.paymentMethod()
        );

        return paymentRepository.update(updated);
    }

    /**
     * Deletes an existing payment.
     *
     * @param paymentId the ID of the payment
     * @return true if deleted, false if not found
     */
    public boolean delete(int paymentId) {

        ValidationUtils.requirePositiveId(
                paymentId, "Payment ID");

        return paymentRepository.delete(paymentId);
    }

    /**
     * Retrieves the reservation associated with a payment.
     *
     * @param paymentId the ID of the payment
     * @return an Optional containing the associated reservation
     */
    public Optional<Reservation> getReservation(int paymentId) {

        return findById(paymentId)
                .flatMap(payment ->
                        reservationRepository.findById(
                                payment.reservationId()));
    }

    /**
     * Ensures that a reservation exists in the database.
     *
     * @param reservationId the ID of the reservation
     * @throws ValidationException if the reservation does not exist
     */
    private void requireReservationExists(int reservationId) {

        if (reservationRepository
                .findById(reservationId).isEmpty()) {

            throw new ValidationException(
                    "Reservation does not exist.");
        }
    }

    /**
     * Validates payment attributes against system requirements.
     *
     * @param payment the payment to validate
     * @throws ValidationException if an attribute is invalid
     */
    private void validatePayment(Payment payment) {

        ValidationUtils.requireNonNull(
                payment, "Payment");

        ValidationUtils.requirePositiveId(
                payment.reservationId(), "Reservation ID");

        ValidationUtils.requireMoney(
                payment.amount(), "Payment amount");

        ValidationUtils.requireNonNull(
                payment.paymentMethod(), "Payment method");
    }
}