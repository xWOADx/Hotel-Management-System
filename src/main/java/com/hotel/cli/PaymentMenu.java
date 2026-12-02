package com.hotel.cli;

import com.hotel.exception.DatabaseException;
import com.hotel.exception.ValidationException;
import com.hotel.model.Payment;
import com.hotel.model.PaymentMethod;
import com.hotel.service.PaymentService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Provides the command-line interface for payment management,
 * including CRUD operations, searching and relationship retrieval.
 */
public final class PaymentMenu {

    private final PaymentService paymentService;
    private final ConsoleInput input;

    /**
     * Constructs the payment management menu.
     *
     * @param paymentService the payment management service
     * @param input the shared console input handler
     */
    public PaymentMenu(
            PaymentService paymentService,
            ConsoleInput input) {

        this.paymentService = paymentService;
        this.input = input;
    }

    /**
     * Displays the payment management menu and processes
     * user selections until the user returns.
     */
    public void show() {

        while (true) {

            ConsoleOutput.header("PAYMENT MANAGEMENT");

            System.out.println("""
                    1. Record payment
                    2. Display all payments
                    3. Display payment details
                    4. Update payment
                    5. Delete payment
                    6. Find payment by reservation

                    0. Back to main menu
                    """);

            try {

                int choice = input.readInt("Enter your choice");

                switch (choice) {

                    case 1 -> createPayment();
                    case 2 -> displayAllPayments();
                    case 3 -> displayPaymentDetails();
                    case 4 -> updatePayment();
                    case 5 -> deletePayment();
                    case 6 -> findPaymentByReservation();

                    case 0 -> {
                        return;
                    }

                    default -> ConsoleOutput.error(
                            "Invalid menu option.");
                }

            } catch (ValidationException | DatabaseException e) {

                ConsoleOutput.error(e.getMessage());
            }
        }
    }

    /**
     * Reads payment information and records a new payment.
     */
    private void createPayment() {

        ConsoleOutput.header("RECORD PAYMENT");

        Payment payment = readPayment(null);

        int paymentId = paymentService.create(payment);

        ConsoleOutput.success(
                "Payment recorded successfully. ID: "
                        + paymentId);
    }

    /**
     * Displays all recorded payments.
     */
    private void displayAllPayments() {

        ConsoleOutput.header("ALL PAYMENTS");

        ConsoleOutput.printList(
                paymentService.findAll());
    }

    /**
     * Displays a payment and its associated reservation.
     */
    private void displayPaymentDetails() {

        ConsoleOutput.header("PAYMENT DETAILS");

        int paymentId = input.readInt("Payment ID");

        Optional<Payment> result =
                paymentService.findById(paymentId);

        if (result.isEmpty()) {

            ConsoleOutput.info("Payment not found.");
            return;
        }

        ConsoleOutput.header("PAYMENT INFORMATION");

        ConsoleOutput.printRecord(result.get());

        ConsoleOutput.header("ASSOCIATED RESERVATION");

        ConsoleOutput.printOptional(
                paymentService.getReservation(paymentId));
    }

    /**
     * Reads updated information for an existing payment.
     */
    private void updatePayment() {

        ConsoleOutput.header("UPDATE PAYMENT");

        int paymentId = input.readInt("Payment ID");

        Optional<Payment> result =
                paymentService.findById(paymentId);

        if (result.isEmpty()) {

            ConsoleOutput.info("Payment not found.");
            return;
        }

        ConsoleOutput.info("Current payment information:");

        ConsoleOutput.printRecord(result.get());

        Payment updated = readPayment(result.get());

        ConsoleOutput.printResult(
                paymentService.update(updated),
                "Payment updated successfully.");
    }

    /**
     * Deletes an existing payment record after confirmation.
     */
    private void deletePayment() {

        ConsoleOutput.header("DELETE PAYMENT");

        int paymentId = input.readInt("Payment ID");

        if (input.confirm("Delete this payment record?")) {

            ConsoleOutput.printResult(
                    paymentService.delete(paymentId),
                    "Payment deleted successfully.");

        } else {

            ConsoleOutput.info("Operation cancelled.");
        }
    }

    /**
     * Searches for a payment using its associated reservation ID.
     */
    private void findPaymentByReservation() {

        ConsoleOutput.header("FIND PAYMENT BY RESERVATION");

        int reservationId =
                input.readInt("Reservation ID");

        Optional<Payment> result =
                paymentService.findByReservationId(reservationId);

        if (result.isEmpty()) {

            ConsoleOutput.info(
                    "No payment recorded for this reservation.");
            return;
        }

        ConsoleOutput.printRecord(result.get());
    }

    /**
     * Reads payment attributes for creation or update.
     * Preserves the reservation ID and payment date
     * during updates.
     *
     * @param existing the existing payment, or null for creation
     * @return the payment containing the entered information
     */
    private Payment readPayment(Payment existing) {

        int paymentId =
                existing == null ? 0 : existing.paymentId();

        int reservationId;

        if (existing == null) {

            reservationId = input.readInt("Reservation ID");

        } else {

            reservationId = existing.reservationId();

            ConsoleOutput.info(
                    "Reservation ID: " + reservationId);
        }

        BigDecimal amount =
                input.readDecimal("Payment amount");

        PaymentMethod paymentMethod =
                input.readEnum(
                        "Payment method",
                        PaymentMethod.class);

        LocalDateTime paymentDate =
                existing == null
                        ? null
                        : existing.paymentDate();

        return new Payment(
                paymentId,
                reservationId,
                amount,
                paymentDate,
                paymentMethod
        );
    }
}