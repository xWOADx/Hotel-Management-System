package com.hotel.gui.dialog;

import com.hotel.gui.GuiContext;
import com.hotel.gui.state.ApplicationData;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.*;
import com.hotel.util.ValidationUtils;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.math.BigDecimal;

/**
 * Provides the payment creation and editing form.
 */
public final class PaymentForm extends VBox {

    private final ApplicationData data;

    private final Payment existing;

    private final ComboBox<Reservation> reservation =
            new ComboBox<>();

    private final ComboBox<PaymentMethod> method =
            new ComboBox<>();

    private final TextField amount =
            EntityPageSupport.field("");

    private final Label reservationSummary =
            new Label();

    /**
     * Constructs a payment form.
     *
     * @param context the graphical application context
     * @param existing the existing payment, or null
     */
    public PaymentForm(
            GuiContext context,
            Payment existing) {

        data = context.getApplicationData();

        this.existing = existing;

        configureReservationSelector();

        configurePaymentMethods();

        populateExisting();

        build();
    }

    /**
     * Configures the eligible reservation selector.
     */
    private void configureReservationSelector() {

        reservation.getItems().setAll(

                data.getReservations().stream()

                        .filter(value ->

                                existing != null

                                        ? value.reservationId()
                                        == existing.reservationId()

                                        : data.getPayments().stream()

                                        .noneMatch(payment ->
                                                payment.reservationId()
                                                        == value.reservationId()))

                        .toList()
        );

        reservation.setMaxWidth(Double.MAX_VALUE);

        reservation.setPromptText(
                "Select an unpaid reservation");

        reservation.setConverter(new StringConverter<>() {

            /**
             * Formats a reservation for display.
             */
            @Override
            public String toString(Reservation value) {

                if (value == null) {
                    return "";
                }

                return "#" + value.reservationId()

                        + " — "

                        + resolveGuestName(value.guestId());
            }

            /**
             * Converts editable text into a reservation.
             */
            @Override
            public Reservation fromString(String text) {
                return null;
            }
        });

        reservation.valueProperty().addListener(

                (observable, oldValue, newValue) ->

                        updateReservationSummary(newValue)
        );
    }

    /**
     * Configures the payment method selector.
     */
    private void configurePaymentMethods() {

        method.getItems().setAll(
                PaymentMethod.values());

        method.setMaxWidth(Double.MAX_VALUE);

        method.setPromptText("Select payment method");

        method.setConverter(new StringConverter<>() {

            /**
             * Formats a payment method.
             */
            @Override
            public String toString(PaymentMethod value) {

                if (value == null) {
                    return "";
                }

                return switch (value) {

                    case CASH -> "Cash";

                    case CARD -> "Card";

                    case BANK_TRANSFER -> "Bank transfer";
                };
            }

            /**
             * Converts editable text into a payment method.
             */
            @Override
            public PaymentMethod fromString(String text) {
                return null;
            }
        });
    }

    /**
     * Populates the existing payment information.
     */
    private void populateExisting() {

        if (existing == null) {
            return;
        }

        reservation.getItems().stream()

                .filter(value ->
                        value.reservationId()
                                == existing.reservationId())

                .findFirst()

                .ifPresent(reservation::setValue);

        reservation.setDisable(true);

        method.setValue(existing.paymentMethod());

        amount.setText(
                existing.amount().toPlainString());
    }

    /**
     * Builds the payment form interface.
     */
    private void build() {

        setSpacing(18);

        getStyleClass().add("entity-form");

        GridPane form = new GridPane();

        form.setHgap(18);

        form.setVgap(14);

        ColumnConstraints labels =
                new ColumnConstraints();

        labels.setMinWidth(130);

        ColumnConstraints inputs =
                new ColumnConstraints();

        inputs.setHgrow(Priority.ALWAYS);

        inputs.setFillWidth(true);

        form.getColumnConstraints().addAll(
                labels, inputs);

        amount.setPromptText("e.g. 1500.00");

        EntityPageSupport.addField(
                form, 0, "Reservation *", reservation);

        EntityPageSupport.addField(
                form, 1, "Amount *", amount);

        EntityPageSupport.addField(
                form, 2, "Payment method *", method);

        reservationSummary.setWrapText(true);

        reservationSummary.getStyleClass().add(
                "payment-reservation-summary");

        Label hint = new Label(

                "Each reservation may have only one payment. "
                        + "The payment date is recorded automatically "
                        + "when a new payment is created.");

        hint.setWrapText(true);

        hint.getStyleClass().add("form-hint");

        getChildren().addAll(

                form,

                reservationSummary,

                hint
        );

        updateReservationSummary(reservation.getValue());
    }

    /**
     * Resolves a guest identifier to a full name.
     *
     * @param guestId the guest identifier
     * @return the guest name
     */
    private String resolveGuestName(int guestId) {

        return data.getGuests().stream()

                .filter(guest ->
                        guest.guestId() == guestId)

                .map(guest ->
                        guest.firstName()
                                + " "
                                + guest.lastName())

                .findFirst()

                .orElse("#" + guestId);
    }

    /**
     * Resolves a hotel identifier to its name.
     *
     * @param hotelId the hotel identifier
     * @return the hotel name
     */
    private String resolveHotelName(int hotelId) {

        return data.getHotels().stream()

                .filter(hotel ->
                        hotel.hotelId() == hotelId)

                .map(Hotel::name)

                .findFirst()

                .orElse("#" + hotelId);
    }

    /**
     * Calculates the selected reservation's total room cost.
     *
     * @param value the selected reservation
     * @return the calculated reservation cost
     */
    private BigDecimal calculateCost(Reservation value) {

        return data.getReservationRooms().stream()

                .filter(assignment ->
                        assignment.reservationId()
                                == value.reservationId())

                .map(ReservationRoom::nightlyRate)

                .reduce(BigDecimal.ZERO, BigDecimal::add)

                .multiply(BigDecimal.valueOf(
                        value.numberOfNights()));
    }

    /**
     * Updates the reservation summary and suggested amount.
     *
     * @param value the selected reservation
     */
    private void updateReservationSummary(
            Reservation value) {

        if (value == null) {

            reservationSummary.setText(
                    "Select a reservation to display its details.");

            return;
        }

        BigDecimal cost = calculateCost(value);

        reservationSummary.setText(

                "Guest: "

                        + resolveGuestName(value.guestId())

                        + "\nHotel: "

                        + resolveHotelName(value.hotelId())

                        + "\nStay: "

                        + value.checkInDate()

                        + " to "

                        + value.checkOutDate()

                        + "\nReservation total: "

                        + cost.toPlainString()
        );

        if (existing == null) {

            amount.setText(cost.toPlainString());
        }
    }

    /**
     * Validates and collects the payment information.
     *
     * @return the validated payment record
     */
    public Payment collect() {

        ValidationUtils.requireNonNull(
                reservation.getValue(), "Reservation");

        ValidationUtils.requireNonNull(
                method.getValue(), "Payment method");

        BigDecimal paymentAmount;

        try {

            paymentAmount = new BigDecimal(
                    amount.getText().trim());

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Payment amount must be a valid monetary amount.");
        }

        ValidationUtils.requireMoney(
                paymentAmount, "Payment amount");

        return new Payment(

                existing == null
                        ? 0 : existing.paymentId(),

                reservation.getValue().reservationId(),

                paymentAmount,

                existing == null
                        ? null : existing.paymentDate(),

                method.getValue()
        );
    }
}