package com.hotel.gui.component;

import com.hotel.gui.GuiContext;
import com.hotel.gui.state.ApplicationData;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.*;

import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Displays room information and associated database records.
 */
public final class RoomDetailsPane extends VBox {

    private final ApplicationData data;

    private final Label title = new Label();

    private final Label subtitle = new Label();

    private final Label status = new Label();

    private final Label hotelName = new Label();

    private final Label hotelAddress = new Label();

    private final Label typeName = new Label();

    private final Label typeDescription = new Label();

    private final Label capacity = new Label();

    private final Label basePrice = new Label();

    private final Label floor = new Label();

    private final Label reservationCount = new Label();

    private final TableView<ReservationRoom> assignments =
            EntityPageSupport.table();

    private final Map<Integer, Reservation> reservationIndex =
            new HashMap<>();

    private final TabPane tabs = new TabPane();

    /**
     * Constructs the room details component.
     *
     * @param context the graphical application context
     */
    public RoomDetailsPane(GuiContext context) {

        data = context.getApplicationData();

        getStyleClass().add("card");

        setSpacing(16);

        build();

        setRoom(null);
    }

    /**
     * Builds the room details interface.
     */
    private void build() {

        title.getStyleClass().add("section-title");

        subtitle.getStyleClass().add("subtitle");

        status.getStyleClass().add("status-badge");

        configureAssignmentTable();

        tabs.setTabClosingPolicy(
                TabPane.TabClosingPolicy.UNAVAILABLE);

        tabs.getTabs().addAll(

                new Tab("Overview", createOverview()),

                new Tab("Hotel", createHotelPane()),

                new Tab("Room type", createTypePane()),

                new Tab("Reservations", assignments)
        );

        tabs.setPrefHeight(330);

        getChildren().addAll(
                title, subtitle, status, tabs);
    }

    /**
     * Creates the room overview.
     *
     * @return the overview grid
     */
    private GridPane createOverview() {

        GridPane grid = new GridPane();

        grid.setHgap(16);

        grid.setVgap(16);

        grid.getStyleClass().add("hotel-overview");

        for (int i = 0; i < 2; i++) {

            ColumnConstraints column =
                    new ColumnConstraints();

            column.setPercentWidth(50);

            column.setHgrow(Priority.ALWAYS);

            grid.getColumnConstraints().add(column);
        }

        grid.add(metric("Floor", floor), 0, 0);

        grid.add(metric("Maximum occupancy", capacity), 1, 0);

        grid.add(metric("Nightly base price", basePrice), 0, 1);

        grid.add(metric("Associated reservations",
                reservationCount), 1, 1);

        return grid;
    }

    /**
     * Creates a room metric card.
     *
     * @param name the metric name
     * @param value the metric value
     * @return the metric card
     */
    private VBox metric(String name, Label value) {

        Label label = new Label(name);

        label.getStyleClass().add("muted-text");

        value.getStyleClass().add("stat-value");

        VBox box = new VBox(8, label, value);

        box.getStyleClass().add("relationship-metric");

        box.setMaxWidth(Double.MAX_VALUE);

        return box;
    }

    /**
     * Creates the associated hotel information pane.
     *
     * @return the hotel information pane
     */
    private VBox createHotelPane() {

        hotelName.getStyleClass().add("section-title");

        hotelAddress.getStyleClass().add("subtitle");

        hotelAddress.setWrapText(true);

        VBox pane = new VBox(

                12,

                new Label("Associated hotel"),

                hotelName,

                hotelAddress
        );

        pane.getStyleClass().add("relationship-pane");

        return pane;
    }

    /**
     * Creates the associated room type information pane.
     *
     * @return the room type information pane
     */
    private VBox createTypePane() {

        typeName.getStyleClass().add("section-title");

        typeDescription.getStyleClass().add("subtitle");

        typeDescription.setWrapText(true);

        VBox pane = new VBox(

                12,

                new Label("Associated room type"),

                typeName,

                typeDescription
        );

        pane.getStyleClass().add("relationship-pane");

        return pane;
    }

    /**
     * Configures the reservation association table.
     */
    private void configureAssignmentTable() {

        assignments.getColumns().add(

                EntityPageSupport.column(

                        "Reservation ID",

                        ReservationRoom::reservationId
                ));

        assignments.getColumns().add(

                EntityPageSupport.column(

                        "Guest",

                        assignment -> resolveGuestName(
                                assignment.reservationId())
                ));

        assignments.getColumns().add(

                EntityPageSupport.column(

                        "Check-in",

                        assignment -> {

                            Reservation reservation =
                                    reservationIndex.get(
                                            assignment.reservationId());

                            return reservation == null
                                    ? null
                                    : reservation.checkInDate();
                        }
                ));

        assignments.getColumns().add(

                EntityPageSupport.column(

                        "Check-out",

                        assignment -> {

                            Reservation reservation =
                                    reservationIndex.get(
                                            assignment.reservationId());

                            return reservation == null
                                    ? null
                                    : reservation.checkOutDate();
                        }
                ));

        assignments.getColumns().add(

                EntityPageSupport.column(

                        "Status",

                        assignment -> {

                            Reservation reservation =
                                    reservationIndex.get(
                                            assignment.reservationId());

                            return reservation == null
                                    ? null
                                    : reservation.status();
                        }
                ));

        assignments.getColumns().add(

                EntityPageSupport.column(

                        "Nightly rate",

                        ReservationRoom::nightlyRate
                ));
    }

    /**
     * Resolves the guest name for a reservation.
     *
     * @param reservationId the reservation identifier
     * @return the guest name
     */
    private String resolveGuestName(int reservationId) {

        Reservation reservation =
                reservationIndex.get(reservationId);

        if (reservation == null) {

            return "Unavailable";
        }

        return data.getGuests().stream()

                .filter(guest ->
                        guest.guestId() == reservation.guestId())

                .map(guest ->
                        guest.firstName() + " " + guest.lastName())

                .findFirst()

                .orElse("#" + reservation.guestId());
    }

    /**
     * Displays the selected room and its associated records.
     *
     * @param room the selected room
     */
    public void setRoom(Room room) {

        if (room == null) {

            clear();

            return;
        }

        tabs.setDisable(false);

        title.setText("Room " + room.roomNumber());

        subtitle.setText("Room ID #" + room.roomId());

        floor.setText(String.valueOf(room.floor()));

        updateStatus(room.operationalStatus());

        displayHotel(room.hotelId());

        displayRoomType(room.roomTypeId());

        reservationIndex.clear();

        for (Reservation reservation : data.getReservations()) {

            reservationIndex.put(
                    reservation.reservationId(),
                    reservation);
        }

        assignments.getItems().setAll(

                data.getReservationRooms().stream()

                        .filter(assignment ->
                                assignment.roomId() == room.roomId())

                        .toList()
        );

        assignments.refresh();

        reservationCount.setText(

                String.valueOf(assignments.getItems().size()));
    }

    /**
     * Updates the room operational status badge.
     *
     * @param value the operational status
     */
    private void updateStatus(OperationalStatus value) {

        status.setText(value.name().replace('_', ' '));

        status.getStyleClass().setAll(

                "label",

                "status-badge",

                switch (value) {

                    case OPERATIONAL -> "status-success";

                    case MAINTENANCE -> "status-warning";

                    case OUT_OF_SERVICE -> "status-danger";
                }
        );
    }

    /**
     * Displays the associated hotel.
     *
     * @param hotelId the hotel identifier
     */
    private void displayHotel(int hotelId) {

        Hotel hotel = data.getHotels().stream()

                .filter(value -> value.hotelId() == hotelId)

                .findFirst()

                .orElse(null);

        if (hotel == null) {

            hotelName.setText("Hotel unavailable");

            hotelAddress.setText("");

            return;
        }

        hotelName.setText(
                hotel.name() + "  •  #" + hotel.hotelId());

        hotelAddress.setText(

                hotel.street() + ", "

                        + hotel.city() + ", "

                        + hotel.region() + ", "

                        + hotel.country()
        );
    }

    /**
     * Displays the associated room type.
     *
     * @param roomTypeId the room type identifier
     */
    private void displayRoomType(int roomTypeId) {

        RoomType roomType = data.getRoomTypes().stream()

                .filter(value ->
                        value.roomTypeId() == roomTypeId)

                .findFirst()

                .orElse(null);

        if (roomType == null) {

            typeName.setText("Room type unavailable");

            typeDescription.setText("");

            capacity.setText("—");

            basePrice.setText("—");

            return;
        }

        typeName.setText(

                roomType.typeName()
                        + "  •  #" + roomType.roomTypeId());

        typeDescription.setText(

                roomType.description() == null

                        ? "No description provided."

                        : roomType.description());

        capacity.setText(

                String.valueOf(roomType.maxOccupancy()));

        basePrice.setText(

                roomType.basePrice().toPlainString());
    }

    /**
     * Clears the currently displayed room information.
     */
    private void clear() {

        title.setText("No room selected");

        subtitle.setText(
                "Select a room to inspect its details.");

        status.setText("");

        status.getStyleClass().setAll("label");

        hotelName.setText("");

        hotelAddress.setText("");

        typeName.setText("");

        typeDescription.setText("");

        capacity.setText("—");

        basePrice.setText("—");

        floor.setText("—");

        reservationCount.setText("—");

        assignments.getItems().clear();

        reservationIndex.clear();

        tabs.setDisable(true);
    }
}