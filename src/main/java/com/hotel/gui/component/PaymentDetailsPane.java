package com.hotel.gui.component;

import com.hotel.gui.GuiContext;
import com.hotel.gui.state.ApplicationData;
import com.hotel.model.*;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;

/**
 * Displays payment information and its associated reservation.
 */
public final class PaymentDetailsPane extends VBox {

    private final ApplicationData data;

    private final Label title = new Label();

    private final Label subtitle = new Label();

    private final Label paymentAmount = new Label();

    private final Label reservationCost = new Label();

    private final Label difference = new Label();

    private final Label paymentInformation = new Label();

    private final Label reservationInformation = new Label();

    private final Label guestInformation = new Label();

    private final TabPane tabs = new TabPane();

    /**
     * Constructs the payment details component.
     *
     * @param context the graphical application context
     */
    public PaymentDetailsPane(GuiContext context) {

        data = context.getApplicationData();

        getStyleClass().add("card");

        setSpacing(16);

        build();

        setPayment(null);
    }

    /**
     * Builds the payment details interface.
     */
    private void build() {

        title.getStyleClass().add("section-title");

        subtitle.getStyleClass().add("subtitle");

        tabs.setTabClosingPolicy(
                TabPane.TabClosingPolicy.UNAVAILABLE);

        tabs.getTabs().addAll(

                new Tab("Payment", createInformationPane(
                        "Payment information",
                        paymentInformation)),

                new Tab("Reservation", createInformationPane(
                        "Associated reservation",
                        reservationInformation)),

                new Tab("Guest", createInformationPane(
                        "Associated guest",
                        guestInformation))
        );

        tabs.setPrefHeight(280);

        HBox summary = new HBox(

                12,

                metric("Recorded payment", paymentAmount),

                metric("Reservation cost", reservationCost),

                metric("Cost minus payment", difference)
        );

        getChildren().addAll(

                title,

                subtitle,

                summary,

                tabs
        );
    }

    /**
     * Creates a financial summary metric.
     *
     * @param name the metric name
     * @param value the metric value
     * @return the metric container
     */
    private VBox metric(String name, Label value) {

        Label label = new Label(name);

        label.getStyleClass().add("muted-text");

        label.setWrapText(true);

        value.getStyleClass().add("stat-value");

        VBox box = new VBox(8, label, value);

        box.getStyleClass().add("relationship-metric");

        box.setMaxWidth(Double.MAX_VALUE);

        box.setPrefWidth(0);

        HBox.setHgrow(box, Priority.ALWAYS);

        return box;
    }

    /**
     * Creates an information tab.
     *
     * @param heading the information heading
     * @param information the displayed information
     * @return the information container
     */
    private VBox createInformationPane(
            String heading,
            Label information) {

        Label label = new Label(heading);

        label.getStyleClass().add("section-title");

        information.setWrapText(true);

        information.getStyleClass().add(
                "payment-detail-text");

        VBox pane = new VBox(14, label, information);

        pane.setAlignment(Pos.TOP_LEFT);

        pane.getStyleClass().add("relationship-pane");

        return pane;
    }

    /**
     * Displays a payment and its associated records.
     *
     * @param payment the selected payment
     */
    public void setPayment(Payment payment) {

        if (payment == null) {

            clear();

            return;
        }

        tabs.setDisable(false);

        title.setText(
                "Payment #" + payment.paymentId());

        subtitle.setText(

                payment.paymentMethod().name()
                        .replace('_', ' ')

                        + "  •  Reservation #"

                        + payment.reservationId());

        paymentAmount.setText(
                payment.amount().toPlainString());

        paymentInformation.setText(

                "Payment ID: " + payment.paymentId()

                        + "\nReservation ID: "
                        + payment.reservationId()

                        + "\nAmount: "
                        + payment.amount().toPlainString()

                        + "\nPayment method: "
                        + payment.paymentMethod().name()
                        .replace('_', ' ')

                        + "\nPayment date: "
                        + payment.paymentDate()
        );

        Reservation reservation = data.getReservations()

                .stream()

                .filter(value ->
                        value.reservationId()
                                == payment.reservationId())

                .findFirst()

                .orElse(null);

        if (reservation == null) {

            reservationInformation.setText(
                    "Associated reservation unavailable.");

            guestInformation.setText(
                    "Associated guest unavailable.");

            reservationCost.setText("—");

            difference.setText("—");

            difference.getStyleClass().removeAll(

                    "payment-positive-value",

                    "payment-negative-value",

                    "payment-balanced-value"
            );

            return;
        }

        displayReservation(reservation);

        displayGuest(reservation.guestId());

        updateFinancialSummary(payment, reservation);
    }

    /**
     * Displays the associated reservation.
     *
     * @param reservation the associated reservation
     */
    private void displayReservation(
            Reservation reservation) {

        String hotelName = data.getHotels().stream()

                .filter(hotel ->
                        hotel.hotelId()
                                == reservation.hotelId())

                .map(Hotel::name)

                .findFirst()

                .orElse("#" + reservation.hotelId());

        reservationInformation.setText(

                "Reservation ID: "
                        + reservation.reservationId()

                        + "\nHotel: " + hotelName

                        + "\nCheck-in: "
                        + reservation.checkInDate()

                        + "\nCheck-out: "
                        + reservation.checkOutDate()

                        + "\nNumber of nights: "
                        + reservation.numberOfNights()

                        + "\nAdults: "
                        + reservation.numOfAdults()

                        + "\nChildren: "
                        + reservation.numOfChildren()

                        + "\nStatus: "
                        + reservation.status().name()
                        .replace('_', ' ')
        );
    }

    /**
     * Displays the guest associated with the reservation.
     *
     * @param guestId the guest identifier
     */
    private void displayGuest(int guestId) {

        guestInformation.setText(

                data.getGuests().stream()

                        .filter(guest ->
                                guest.guestId() == guestId)

                        .findFirst()

                        .map(guest ->

                                "Guest ID: " + guest.guestId()

                                        + "\nName: "
                                        + guest.firstName()
                                        + " "
                                        + guest.lastName()

                                        + "\nIdentity: "
                                        + guest.idNumber()

                                        + "\nPhone: "
                                        + guest.phoneNumber()

                                        + "\nEmail: "

                                        + (guest.email() == null

                                        ? "Not provided"

                                        : guest.email()))

                        .orElse("Associated guest unavailable.")
        );
    }

    /**
     * Calculates the reservation cost and payment difference.
     *
     * @param payment the recorded payment
     * @param reservation the associated reservation
     */
    private void updateFinancialSummary(
            Payment payment,
            Reservation reservation) {

        BigDecimal cost = data.getReservationRooms()

                .stream()

                .filter(value ->
                        value.reservationId()
                                == reservation.reservationId())

                .map(ReservationRoom::nightlyRate)

                .reduce(BigDecimal.ZERO, BigDecimal::add)

                .multiply(BigDecimal.valueOf(
                        reservation.numberOfNights()));

        BigDecimal balance = cost.subtract(
                payment.amount());

        reservationCost.setText(cost.toPlainString());

        difference.setText(balance.toPlainString());

        difference.getStyleClass().removeAll(

                "payment-positive-value",

                "payment-negative-value",

                "payment-balanced-value"
        );

        difference.getStyleClass().add(

                balance.signum() > 0

                        ? "payment-positive-value"

                        : balance.signum() < 0

                        ? "payment-negative-value"

                        : "payment-balanced-value"
        );
    }

    /**
     * Clears the displayed payment information.
     */
    private void clear() {

        title.setText("No payment selected");

        subtitle.setText(
                "Select a payment to inspect its details.");

        paymentAmount.setText("—");

        reservationCost.setText("—");

        difference.setText("—");

        difference.getStyleClass().removeAll(

                "payment-positive-value",

                "payment-negative-value",

                "payment-balanced-value"
        );

        paymentInformation.setText("");

        reservationInformation.setText("");

        guestInformation.setText("");

        tabs.setDisable(true);
    }
}