package com.hotel.gui.component;

import com.hotel.gui.GuiContext;
import com.hotel.gui.state.ApplicationData;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.*;

import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Displays guest information and associated reservations.
 */
public final class GuestDetailsPane extends VBox {

    private final GuiContext context;

    private final ApplicationData data;

    private Task<List<Reservation>> reservationTask;

    private final Label avatar = new Label();

    private final Label title = new Label();

    private final Label subtitle = new Label();

    private final Label firstName = new Label();

    private final Label lastName = new Label();

    private final Label identity = new Label();

    private final Label phone = new Label();

    private final Label email = new Label();

    private final Label reservationCount = new Label();

    private final Label activeCount = new Label();

    private final Label completedCount = new Label();

    private final TableView<Reservation> reservations =
            EntityPageSupport.table();

    private final TabPane tabs = new TabPane();

    /**
     * Constructs the guest details component.
     *
     * @param context the graphical application context
     */
    public GuestDetailsPane(GuiContext context) {

        this.context = context;

        data = context.getApplicationData();

        getStyleClass().add("card");

        setSpacing(16);

        build();

        setGuest(null);
    }

    /**
     * Builds the guest details interface.
     */
    private void build() {

        avatar.getStyleClass().add("guest-avatar");

        avatar.setMinSize(56, 56);

        avatar.setAlignment(Pos.CENTER);

        title.getStyleClass().add("section-title");

        subtitle.getStyleClass().add("subtitle");

        VBox heading = new VBox(5, title, subtitle);

        HBox header = new HBox(14, avatar, heading);

        header.setAlignment(Pos.CENTER_LEFT);

        configureReservationTable();

        tabs.setTabClosingPolicy(
                TabPane.TabClosingPolicy.UNAVAILABLE);

        tabs.getTabs().addAll(

                new Tab("Profile", createProfile()),

                new Tab("Reservations", reservations)
        );

        tabs.setPrefHeight(360);

        getChildren().addAll(header, tabs);
    }

    /**
     * Creates the guest profile interface.
     *
     * @return the profile container
     */
    private VBox createProfile() {

        GridPane information = new GridPane();

        information.setHgap(24);

        information.setVgap(16);

        for (int i = 0; i < 2; i++) {

            ColumnConstraints column =
                    new ColumnConstraints();

            column.setPercentWidth(50);

            column.setHgrow(Priority.ALWAYS);

            information.getColumnConstraints()
                    .add(column);
        }

        information.add(
                profileField("First name", firstName),
                0, 0);

        information.add(
                profileField("Last name", lastName),
                1, 0);

        information.add(
                profileField("Identity number", identity),
                0, 1);

        information.add(
                profileField("Phone number", phone),
                1, 1);

        information.add(
                profileField("Email address", email),
                0, 2, 2, 1);

        HBox metrics = new HBox(

                12,

                metric("Total reservations", reservationCount),

                metric("Active reservations", activeCount),

                metric("Completed stays", completedCount)
        );

        VBox profile = new VBox(

                20,

                information,

                new Separator(),

                metrics
        );

        profile.getStyleClass().add("relationship-pane");

        return profile;
    }

    /**
     * Creates a labeled guest information field.
     *
     * @param name the field name
     * @param value the field value
     * @return the information field
     */
    private VBox profileField(String name, Label value) {

        Label label = new Label(name);

        label.getStyleClass().add("muted-text");

        value.getStyleClass().add("guest-profile-value");

        value.setWrapText(true);

        return new VBox(6, label, value);
    }

    /**
     * Creates a reservation metric card.
     *
     * @param name the metric name
     * @param value the metric value
     * @return the metric card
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
     * Configures the associated reservation records table.
     */
    private void configureReservationTable() {

        reservations.getColumns().add(

                EntityPageSupport.column(

                        "ID",

                        Reservation::reservationId
                ));

        reservations.getColumns().add(

                EntityPageSupport.column(

                        "Hotel",

                        reservation -> resolveHotelName(
                                reservation.hotelId())
                ));

        reservations.getColumns().add(

                EntityPageSupport.column(

                        "Check-in",

                        Reservation::checkInDate
                ));

        reservations.getColumns().add(

                EntityPageSupport.column(

                        "Check-out",

                        Reservation::checkOutDate
                ));

        reservations.getColumns().add(

                EntityPageSupport.column(

                        "Nights",

                        Reservation::numberOfNights
                ));

        reservations.getColumns().add(

                EntityPageSupport.column(

                        "Adults",

                        Reservation::numOfAdults
                ));

        reservations.getColumns().add(

                EntityPageSupport.column(

                        "Children",

                        Reservation::numOfChildren
                ));

        reservations.getColumns().add(
                createStatusColumn());

        reservations.getColumns().add(

                EntityPageSupport.column(

                        "Created at",

                        Reservation::reservationDate
                ));
    }

    /**
     * Creates the styled reservation status column.
     *
     * @return the reservation status column
     */
    private TableColumn<Reservation, ReservationStatus>
    createStatusColumn() {

        TableColumn<Reservation, ReservationStatus> column =

                EntityPageSupport.column(

                        "Status",

                        Reservation::status
                );

        column.setCellFactory(view -> new TableCell<>() {

            private final Label badge = new Label();

            /**
             * Updates the displayed reservation status.
             */
            @Override
            protected void updateItem(

                    ReservationStatus status,

                    boolean empty) {

                super.updateItem(status, empty);

                setText(null);

                if (empty || status == null) {

                    setGraphic(null);

                    return;
                }

                badge.setText(
                        status.name().replace('_', ' '));

                badge.getStyleClass().setAll(

                        "label",

                        "status-badge",

                        switch (status) {

                            case CONFIRMED -> "status-info";

                            case CHECKED_IN -> "status-success";

                            case COMPLETED -> "status-neutral";

                            case CANCELLED -> "status-danger";
                        }
                );

                setGraphic(badge);
            }
        });

        column.setMinWidth(120);

        return column;
    }

    /**
     * Resolves a hotel identifier to its name.
     *
     * @param hotelId the hotel identifier
     * @return the associated hotel name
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
     * Displays a guest and retrieves all associated
     * reservations from the database.
     *
     * @param guest the selected guest
     */
    public void setGuest(Guest guest) {

        if (reservationTask != null) {

            reservationTask.cancel();

            reservationTask = null;
        }

        clear();

        if (guest == null) {

            return;
        }

        tabs.setDisable(false);

        avatar.setText(

                initial(guest.firstName())

                        + initial(guest.lastName()));

        title.setText(

                guest.firstName()

                        + " "

                        + guest.lastName());

        subtitle.setText(
                "Registered guest #" + guest.guestId());

        firstName.setText(guest.firstName());

        lastName.setText(guest.lastName());

        identity.setText(guest.idNumber());

        phone.setText(guest.phoneNumber());

        email.setText(

                guest.email() == null

                        ? "Not provided"

                        : guest.email());

        reservationTask = context.getTaskManager().execute(

                () -> context.getApplicationContext()
                        .getGuestService()
                        .getReservations(guest.guestId()),

                associatedReservations -> {

                    reservationTask = null;

                    displayReservations(
                            associatedReservations);
                },

                error -> {

                    reservationTask = null;

                    String message = error.getMessage();

                    context.getNotificationManager().error(

                            message == null || message.isBlank()

                                    ? "Failed to load guest reservations."

                                    : message
                    );
                }
        );
    }

    /**
     * Displays associated reservations and calculates
     * reservation statistics.
     *
     * @param associatedReservations the guest reservations
     */
    private void displayReservations(
            List<Reservation> associatedReservations) {

        reservations.getItems().setAll(
                associatedReservations);

        reservations.refresh();

        reservationCount.setText(

                String.valueOf(
                        associatedReservations.size()));

        long active = associatedReservations.stream()

                .filter(reservation ->

                        reservation.status()
                                == ReservationStatus.CONFIRMED

                                || reservation.status()
                                == ReservationStatus.CHECKED_IN)

                .count();

        long completed = associatedReservations.stream()

                .filter(reservation ->

                        reservation.status()
                                == ReservationStatus.COMPLETED)

                .count();

        activeCount.setText(String.valueOf(active));

        completedCount.setText(String.valueOf(completed));
    }

    /**
     * Extracts the first Unicode character of a name.
     *
     * @param name the name
     * @return the uppercase initial
     */
    private String initial(String name) {

        if (name == null || name.isBlank()) {

            return "";
        }

        String value = name.strip();

        return new String(

                Character.toChars(value.codePointAt(0))

        ).toUpperCase(java.util.Locale.ROOT);
    }

    /**
     * Clears the displayed guest information.
     */
    private void clear() {

        avatar.setText("?");

        title.setText("No guest selected");

        subtitle.setText(
                "Select a guest to inspect their profile.");

        firstName.setText("—");

        lastName.setText("—");

        identity.setText("—");

        phone.setText("—");

        email.setText("—");

        reservationCount.setText("—");

        activeCount.setText("—");

        completedCount.setText("—");

        reservations.getItems().clear();

        tabs.setDisable(true);
    }
}