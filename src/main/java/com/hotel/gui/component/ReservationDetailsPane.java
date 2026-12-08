package com.hotel.gui.component;

import com.hotel.gui.GuiContext;
import com.hotel.gui.dialog.ReservationRoomForm;
import com.hotel.gui.state.ApplicationData;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.*;
import com.hotel.service.ReservationService;

import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Displays reservation details and manages room associations.
 */
public final class ReservationDetailsPane extends VBox {

    private final GuiContext context;

    private final ApplicationData data;

    private final ReservationService service;

    private Reservation reservation;

    private Task<ReservationRelationships> relationshipTask;

    private final Map<Integer, Room> roomIndex =
            new HashMap<>();

    private final Label title = new Label();

    private final Label subtitle = new Label();

    private final Label guestDetails = new Label();

    private final Label hotelDetails = new Label();

    private final Label paymentDetails = new Label();

    private final Label total = new Label();

    private final Label nights = new Label();

    private final Label roomCount = new Label();

    private final TableView<ReservationRoom> assignments =
            EntityPageSupport.table();

    private final TabPane tabs = new TabPane();

    private final Button addRoom =
            EntityPageSupport.button(
                    "+ Assign room", "primary-button");

    private final Button editRate =
            EntityPageSupport.button(
                    "Edit nightly rate", "secondary-button");

    private final Button removeRoom =
            EntityPageSupport.button(
                    "Remove room", "danger-button");

    /**
     * Constructs the reservation details component.
     *
     * @param context the graphical application context
     */
    public ReservationDetailsPane(GuiContext context) {

        this.context = context;

        data = context.getApplicationData();

        service = context.getApplicationContext()
                .getReservationService();

        build();

        setReservation(null);
    }

    /**
     * Builds the reservation details interface.
     */
    private void build() {

        setSpacing(16);

        getStyleClass().add("card");

        title.getStyleClass().add("section-title");

        subtitle.getStyleClass().add("subtitle");

        tabs.setTabClosingPolicy(
                TabPane.TabClosingPolicy.UNAVAILABLE);

        tabs.getTabs().addAll(

                new Tab("Overview", createOverview()),

                new Tab("Assigned rooms", createRoomPane()),

                new Tab("Guest", relationshipPane(
                        "Associated guest", guestDetails)),

                new Tab("Hotel", relationshipPane(
                        "Associated hotel", hotelDetails)),

                new Tab("Payment", relationshipPane(
                        "Associated payment", paymentDetails))
        );

        tabs.setPrefHeight(370);

        getChildren().addAll(title, subtitle, tabs);
    }

    /**
     * Creates the reservation summary.
     *
     * @return the overview container
     */
    private HBox createOverview() {

        return new HBox(

                12,

                metric("Number of nights", nights),

                metric("Assigned rooms", roomCount),

                metric("Reservation total", total)
        );
    }

    /**
     * Creates a reservation summary metric.
     *
     * @param name the metric name
     * @param value the metric value
     * @return the metric container
     */
    private VBox metric(String name, Label value) {

        Label label = new Label(name);

        label.getStyleClass().add("muted-text");

        value.getStyleClass().add("stat-value");

        VBox box = new VBox(8, label, value);

        box.getStyleClass().add("relationship-metric");

        box.setMaxWidth(Double.MAX_VALUE);

        box.setPrefWidth(0);

        HBox.setHgrow(box, Priority.ALWAYS);

        return box;
    }

    /**
     * Creates an associated record information pane.
     *
     * @param heading the relationship heading
     * @param details the associated record details
     * @return the relationship pane
     */
    private VBox relationshipPane(
            String heading,
            Label details) {

        Label title = new Label(heading);

        title.getStyleClass().add("section-title");

        details.setWrapText(true);

        details.getStyleClass().add("subtitle");

        VBox box = new VBox(14, title, details);

        box.getStyleClass().add("relationship-pane");

        return box;
    }

    /**
     * Creates the room association management interface.
     *
     * @return the room management container
     */
    private VBox createRoomPane() {

        assignments.getColumns().add(

                EntityPageSupport.column(

                        "Room ID", ReservationRoom::roomId));

        assignments.getColumns().add(

                EntityPageSupport.column(

                        "Room number",

                        value -> resolveRoomNumber(value.roomId())
                ));

        assignments.getColumns().add(

                EntityPageSupport.column(

                        "Nightly rate",

                        ReservationRoom::nightlyRate
                ));

        assignments.getColumns().add(

                EntityPageSupport.column(

                        "Total",

                        value -> value.nightlyRate().multiply(

                                BigDecimal.valueOf(

                                        reservation == null

                                                ? 0

                                                : reservation.numberOfNights()
                                ))
                ));

        addRoom.setOnAction(event -> addAssignment());

        editRate.setOnAction(event -> editAssignment());

        removeRoom.setOnAction(event -> removeAssignment());

        assignments.getSelectionModel()

                .selectedItemProperty().addListener(

                        (observable, oldValue, newValue) ->
                                updateActions());

        context.getTaskManager().busyProperty().addListener(

                (observable, oldValue, newValue) ->
                        updateActions());

        HBox actions = new HBox(
                10, addRoom, editRate, removeRoom);

        actions.setAlignment(Pos.CENTER_LEFT);

        VBox pane = new VBox(12, actions, assignments);

        VBox.setVgrow(assignments, Priority.ALWAYS);

        return pane;
    }

    /**
     * Determines whether room assignments may be modified.
     *
     * @return true for editable reservations
     */
    private boolean isEditable() {

        return reservation != null

                && !tabs.isDisable()

                && (reservation.status()
                == ReservationStatus.CONFIRMED

                || reservation.status()
                == ReservationStatus.CHECKED_IN);
    }

    /**
     * Updates the enabled state of association controls.
     */
    private void updateActions() {

        boolean disabled = !isEditable()

                || relationshipTask != null

                || context.getTaskManager().isBusy();

        boolean noSelection = assignments.getSelectionModel()
                .getSelectedItem() == null;

        addRoom.setDisable(disabled);

        editRate.setDisable(disabled || noSelection);

        removeRoom.setDisable(disabled || noSelection);
    }

    /**
     * Resolves a room number using the retrieved rooms.
     *
     * @param roomId the room identifier
     * @return the room number
     */
    private String resolveRoomNumber(int roomId) {

        Room room = roomIndex.get(roomId);

        return room == null
                ? "#" + roomId
                : room.roomNumber();
    }

    /**
     * Displays the reservation and retrieves all
     * associated records from the database.
     *
     * @param value the selected reservation
     */
    public void setReservation(Reservation value) {

        if (relationshipTask != null) {

            relationshipTask.cancel();

            relationshipTask = null;
        }

        reservation = value;

        clear();

        if (value == null) {

            return;
        }

        title.setText(
                "Reservation #" + value.reservationId());

        subtitle.setText(

                value.status().name().replace('_', ' ')

                        + "  •  "

                        + value.checkInDate()

                        + " to "

                        + value.checkOutDate()
        );

        nights.setText(
                String.valueOf(value.numberOfNights()));

        int id = value.reservationId();

        relationshipTask = context.getTaskManager().execute(

                () -> new ReservationRelationships(

                        service.getRoomAssignments(id),

                        service.getRooms(id),

                        service.getGuest(id),

                        service.getHotel(id),

                        service.getPayment(id)
                ),

                records -> {

                    relationshipTask = null;

                    for (Room room : records.rooms()) {

                        roomIndex.put(room.roomId(), room);
                    }

                    assignments.getItems().setAll(
                            records.assignments());

                    assignments.refresh();

                    roomCount.setText(
                            String.valueOf(
                                    records.assignments().size()));

                    BigDecimal cost = service.calculateTotalCost(
                            value,
                            records.assignments());

                    total.setText(cost.toPlainString());

                    displayGuest(records.guest());

                    displayHotel(records.hotel());

                    displayPayment(records.payment());

                    tabs.setDisable(false);

                    updateActions();
                },

                error -> {

                    relationshipTask = null;

                    context.getNotificationManager().error(
                            "Unable to retrieve reservation details.");

                    updateActions();
                }
        );

        updateActions();
    }

    /**
     * Holds the associated records retrieved
     * for the selected reservation.
     */
    private record ReservationRelationships(

            List<ReservationRoom> assignments,

            List<Room> rooms,

            Optional<Guest> guest,

            Optional<Hotel> hotel,

            Optional<Payment> payment
    ) {
    }

    /**
     * Displays the associated guest information.
     *
     * @param guest the associated guest
     */
    private void displayGuest(Optional<Guest> guest) {

        guestDetails.setText(

                guest.map(value ->

                                value.firstName() + " " + value.lastName()

                                        + "\nGuest ID: " + value.guestId()

                                        + "\nIdentity: " + value.idNumber()

                                        + "\nPhone: " + value.phoneNumber()

                                        + "\nEmail: "

                                        + (value.email() == null

                                        ? "Not provided"

                                        : value.email()))

                        .orElse("Guest unavailable")
        );
    }

    /**
     * Displays the associated hotel information.
     *
     * @param hotel the associated hotel
     */
    private void displayHotel(Optional<Hotel> hotel) {

        hotelDetails.setText(

                hotel.map(value ->

                                value.name()

                                        + "\nHotel ID: " + value.hotelId()

                                        + "\n" + value.street()

                                        + ", " + value.city()

                                        + ", " + value.region()

                                        + ", " + value.country())

                        .orElse("Hotel unavailable")
        );
    }

    /**
     * Displays the associated payment information.
     *
     * @param payment the associated payment
     */
    private void displayPayment(Optional<Payment> payment) {

        paymentDetails.setText(

                payment.map(value ->

                                "Payment #" + value.paymentId()

                                        + "\nAmount: "

                                        + value.amount().toPlainString()

                                        + "\nMethod: "

                                        + value.paymentMethod()

                                        + "\nDate: "

                                        + value.paymentDate())

                        .orElse("No payment has been recorded.")
        );
    }

    /**
     * Retrieves available rooms for the selected reservation.
     */
    private void addAssignment() {

        if (!isEditable()) {
            return;
        }

        Reservation selected = reservation;

        context.getTaskManager().execute(

                () -> context.getApplicationContext()

                        .getRoomService()

                        .findAvailableRooms(

                                selected.hotelId(),

                                selected.checkInDate(),

                                selected.checkOutDate()),

                rooms -> {

                    if (!selected.equals(reservation)

                            || !isEditable()) {

                        return;
                    }

                    List<Room> available = rooms.stream()

                            .filter(room ->

                                    !roomIndex.containsKey(room.roomId()))

                            .toList();

                    if (available.isEmpty()) {

                        context.getNotificationManager().warning(
                                "No additional rooms are available.");

                        return;
                    }

                    ReservationRoomForm form =
                            new ReservationRoomForm(

                                    selected.reservationId(),

                                    available,

                                    data.getRoomTypes(),

                                    null
                            );

                    context.getDialogManager().showForm(

                            "Assign available room",

                            form,

                            540,

                            form::collect

                    ).ifPresent(assignment ->

                            EntityPageSupport.mutate(

                                    context,

                                    () -> service.addRoom(assignment),

                                    "Room assigned successfully."
                            ));
                },

                error -> context.getNotificationManager().error(
                        "Unable to retrieve available rooms.")
        );
    }

    /**
     * Updates the selected association's nightly rate.
     */
    private void editAssignment() {

        ReservationRoom selected =
                assignments.getSelectionModel().getSelectedItem();

        if (!isEditable() || selected == null) {
            return;
        }

        Room room = roomIndex.get(selected.roomId());

        if (room == null) {

            context.getNotificationManager().warning(
                    "The associated room is unavailable.");

            return;
        }

        ReservationRoomForm form =
                new ReservationRoomForm(

                        selected.reservationId(),

                        List.of(room),

                        data.getRoomTypes(),

                        selected
                );

        context.getDialogManager().showForm(

                "Update nightly rate",

                form,

                540,

                form::collect

        ).ifPresent(assignment ->

                EntityPageSupport.mutate(

                        context,

                        () -> service.updateRoom(assignment),

                        "Nightly rate updated successfully."
                ));
    }

    /**
     * Removes the selected room association.
     */
    private void removeAssignment() {

        ReservationRoom selected =
                assignments.getSelectionModel().getSelectedItem();

        if (!isEditable() || selected == null) {
            return;
        }

        if (assignments.getItems().size() <= 1) {

            context.getNotificationManager().warning(
                    "A reservation must retain at least one room.");

            return;
        }

        boolean confirmed =
                context.getDialogManager().confirmDelete(

                        "Remove room?",

                        "Remove this room from the reservation? "
                                + "The room itself will not be deleted."
                );

        if (confirmed) {

            EntityPageSupport.mutate(

                    context,

                    () -> service.removeRoom(

                            selected.reservationId(),

                            selected.roomId()
                    ),

                    "Room assignment removed successfully."
            );
        }
    }

    /**
     * Clears the displayed reservation information.
     */
    private void clear() {

        title.setText("No reservation selected");

        subtitle.setText(
                "Select a reservation to inspect its details.");

        nights.setText("—");

        roomCount.setText("—");

        total.setText("—");

        guestDetails.setText("");

        hotelDetails.setText("");

        paymentDetails.setText("");

        assignments.getItems().clear();

        roomIndex.clear();

        tabs.setDisable(true);

        updateActions();
    }
}