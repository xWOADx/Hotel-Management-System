package com.hotel.gui.component;

import com.hotel.gui.GuiContext;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.service.HotelService;
import com.hotel.model.*;
import com.hotel.util.ValidationUtils;

import javafx.concurrent.Task;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Displays hotel information and associated records.
 */
public final class HotelDetailsPane extends VBox {

    private final GuiContext context;

    private Task<HotelRelationships> relationshipTask;

    private Hotel hotel;

    private final Label title = new Label();

    private final Label address = new Label();

    private final Label rating = new Label();

    private final Label roomCount = new Label();

    private final Label roomTypeCount = new Label();

    private final Label reservationCount = new Label();

    private final Label employeeCount = new Label();

    private final TableView<HotelPhone> phones =
            EntityPageSupport.table();

    private final TableView<Room> rooms =
            EntityPageSupport.table();

    private final TableView<RoomType> roomTypes =
            EntityPageSupport.table();

    private final TableView<Reservation> reservations =
            EntityPageSupport.table();

    private final TableView<Employee> employees =
            EntityPageSupport.table();

    private final TabPane tabs = new TabPane();

    /**
     * Constructs the hotel details component.
     *
     * @param context the graphical application context
     */
    public HotelDetailsPane(GuiContext context) {

        this.context = context;

        getStyleClass().add("card");

        setSpacing(16);

        build();

        setHotel(null);
    }

    /**
     * Builds the hotel details interface.
     */
    private void build() {

        title.getStyleClass().add("section-title");

        address.getStyleClass().add("subtitle");

        rating.getStyleClass().add("hotel-rating");

        configureTables();

        tabs.setTabClosingPolicy(
                TabPane.TabClosingPolicy.UNAVAILABLE);

        tabs.getTabs().addAll(

                new Tab("Overview", createOverview()),

                new Tab("Phones", createPhonePane()),

                new Tab("Rooms", rooms),

                new Tab("Room types", roomTypes),

                new Tab("Reservations", reservations),

                new Tab("Employees", employees)
        );

        tabs.setPrefHeight(320);

        getChildren().addAll(
                title, address, rating, tabs);
    }

    /**
     * Configures the associated-record tables.
     */
    private void configureTables() {

        phones.getColumns().add(
                EntityPageSupport.column(
                        "Phone number",
                        HotelPhone::phoneNumber));

        rooms.getColumns().add(
                EntityPageSupport.column(
                        "ID", Room::roomId));

        rooms.getColumns().add(
                EntityPageSupport.column(
                        "Room", Room::roomNumber));

        rooms.getColumns().add(
                EntityPageSupport.column(
                        "Floor", Room::floor));

        rooms.getColumns().add(
                EntityPageSupport.column(
                        "Type ID", Room::roomTypeId));

        rooms.getColumns().add(
                EntityPageSupport.column(
                        "Status", Room::operationalStatus));

        roomTypes.getColumns().add(
                EntityPageSupport.column(
                        "ID", RoomType::roomTypeId));

        roomTypes.getColumns().add(
                EntityPageSupport.column(
                        "Type", RoomType::typeName));

        roomTypes.getColumns().add(
                EntityPageSupport.column(
                        "Capacity", RoomType::maxOccupancy));

        roomTypes.getColumns().add(
                EntityPageSupport.column(
                        "Base price", RoomType::basePrice));

        roomTypes.getColumns().add(
                EntityPageSupport.column(
                        "Description", RoomType::description));

        reservations.getColumns().add(
                EntityPageSupport.column(
                        "ID", Reservation::reservationId));

        reservations.getColumns().add(
                EntityPageSupport.column(
                        "Guest ID", Reservation::guestId));

        reservations.getColumns().add(
                EntityPageSupport.column(
                        "Check-in", Reservation::checkInDate));

        reservations.getColumns().add(
                EntityPageSupport.column(
                        "Check-out", Reservation::checkOutDate));

        reservations.getColumns().add(
                EntityPageSupport.column(
                        "Status", Reservation::status));

        employees.getColumns().add(
                EntityPageSupport.column(
                        "ID", Employee::employeeId));

        employees.getColumns().add(
                EntityPageSupport.column(
                        "Name",
                        employee -> employee.firstName()
                                + " " + employee.lastName()));

        employees.getColumns().add(
                EntityPageSupport.column(
                        "Job title", Employee::jobTitle));

        employees.getColumns().add(
                EntityPageSupport.column(
                        "Phone", Employee::phoneNumber));

        employees.getColumns().add(
                EntityPageSupport.column(
                        "Email", Employee::email));
    }

    /**
     * Creates the hotel overview metrics.
     *
     * @return the overview container
     */
    private GridPane createOverview() {

        GridPane grid = new GridPane();

        grid.setHgap(16);

        grid.setVgap(16);

        for (int i = 0; i < 2; i++) {

            ColumnConstraints column =
                    new ColumnConstraints();

            column.setPercentWidth(50);

            column.setHgrow(Priority.ALWAYS);

            grid.getColumnConstraints().add(column);
        }

        grid.add(
                metric("Rooms", roomCount), 0, 0);

        grid.add(
                metric("Room types", roomTypeCount), 1, 0);

        grid.add(
                metric("Reservations", reservationCount), 0, 1);

        grid.add(
                metric("Employees", employeeCount), 1, 1);

        grid.getStyleClass().add("hotel-overview");

        return grid;
    }

    /**
     * Creates an overview metric card.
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
     * Creates the phone management interface.
     *
     * @return the phone management container
     */
    private VBox createPhonePane() {

        Button add = EntityPageSupport.button(
                "Add phone", "primary-button");

        Button edit = EntityPageSupport.button(
                "Edit", "secondary-button");

        Button delete = EntityPageSupport.button(
                "Delete", "danger-button");

        add.setOnAction(event -> addPhone());

        edit.setOnAction(event -> editPhone());

        delete.setOnAction(event -> deletePhone());

        add.disableProperty().bind(
                context.getTaskManager().busyProperty());

        edit.disableProperty().bind(
                phones.getSelectionModel()
                        .selectedItemProperty().isNull()
                        .or(context.getTaskManager().busyProperty()));

        delete.disableProperty().bind(
                phones.getSelectionModel()
                        .selectedItemProperty().isNull()
                        .or(context.getTaskManager().busyProperty()));

        HBox toolbar = new HBox(
                10, add, edit, delete);

        VBox pane = new VBox(12, toolbar, phones);

        VBox.setVgrow(phones, Priority.ALWAYS);

        pane.getStyleClass().add("relationship-pane");

        return pane;
    }

    /**
     * Displays the selected hotel and retrieves its
     * associated records from the database.
     *
     * @param hotel the selected hotel
     */
    public void setHotel(Hotel hotel) {

        this.hotel = hotel;

        if (relationshipTask != null) {

            relationshipTask.cancel();

            relationshipTask = null;
        }

        tabs.setDisable(true);

        phones.getItems().clear();

        rooms.getItems().clear();

        roomTypes.getItems().clear();

        reservations.getItems().clear();

        employees.getItems().clear();

        updateCounts();

        if (hotel == null) {

            title.setText("No hotel selected");

            address.setText(
                    "Select a hotel to display its details.");

            rating.setText("");

            return;
        }

        title.setText(hotel.name());

        address.setText(
                hotel.street() + ", "
                        + hotel.city() + ", "
                        + hotel.region() + ", "
                        + hotel.country());

        rating.setText(
                hotel.starRating() == null
                        ? "Not rated"
                        : "★".repeat(hotel.starRating()));

        int id = hotel.hotelId();

        HotelService service = context
                .getApplicationContext()
                .getHotelService();

        relationshipTask = context.getTaskManager().execute(

                () -> new HotelRelationships(

                        service.getPhoneNumbers(id),

                        service.getRooms(id),

                        service.getRoomTypes(id),

                        service.getReservations(id),

                        service.getEmployees(id)
                ),

                records -> {

                    relationshipTask = null;

                    phones.getItems().setAll(
                            records.phones());

                    rooms.getItems().setAll(
                            records.rooms());

                    roomTypes.getItems().setAll(
                            records.roomTypes());

                    reservations.getItems().setAll(
                            records.reservations());

                    employees.getItems().setAll(
                            records.employees());

                    updateCounts();

                    tabs.setDisable(false);
                },

                error -> {

                    relationshipTask = null;

                    String message = error.getMessage();

                    context.getNotificationManager().error(
                            message == null || message.isBlank()
                                    ? "Failed to load hotel details."
                                    : message);
                }
        );
    }

    /**
     * Holds the associated records retrieved
     * for a selected hotel.
     */
    private record HotelRelationships(

            List<HotelPhone> phones,

            List<Room> rooms,

            List<RoomType> roomTypes,

            List<Reservation> reservations,

            List<Employee> employees
    ) {
    }

    /**
     * Updates the hotel overview counters.
     */
    private void updateCounts() {

        roomCount.setText(
                String.valueOf(rooms.getItems().size()));

        roomTypeCount.setText(
                String.valueOf(roomTypes.getItems().size()));

        reservationCount.setText(
                String.valueOf(reservations.getItems().size()));

        employeeCount.setText(
                String.valueOf(employees.getItems().size()));
    }

    /**
     * Adds a phone number to the selected hotel.
     */
    private void addPhone() {

        if (hotel == null) {

            return;
        }

        int hotelId = hotel.hotelId();

        TextField field = EntityPageSupport.field("");

        context.getDialogManager().showForm(

                "Add hotel phone",

                new VBox(10, new Label("Phone number"), field),

                420,

                () -> collectPhone(field)

        ).ifPresent(phone ->

                EntityPageSupport.mutate(

                        context,

                        () -> context.getApplicationContext()
                                .getHotelService()
                                .addPhoneNumber(hotelId, phone),

                        "Phone number added."
                ));
    }

    /**
     * Updates the selected phone number.
     */
    private void editPhone() {

        HotelPhone selected = phones.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            return;
        }

        TextField field = EntityPageSupport.field(
                selected.phoneNumber());

        context.getDialogManager().showForm(

                "Edit hotel phone",

                new VBox(10, new Label("Phone number"), field),

                420,

                () -> collectPhone(field)

        ).ifPresent(phone ->

                EntityPageSupport.mutate(

                        context,

                        () -> context.getApplicationContext()
                                .getHotelService()
                                .updatePhoneNumber(
                                        selected.hotelId(),
                                        selected.phoneNumber(),
                                        phone),

                        "Phone number updated."
                ));
    }

    /**
     * Deletes the selected phone number.
     */
    private void deletePhone() {

        HotelPhone selected = phones.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            return;
        }

        if (phones.getItems().size() <= 1) {

            context.getNotificationManager().warning(
                    "A hotel must retain at least one phone number.");

            return;
        }

        if (!context.getDialogManager().confirmDelete(

                "Delete phone number?",

                "Remove " + selected.phoneNumber()
                        + " from this hotel?")) {

            return;
        }

        EntityPageSupport.mutate(

                context,

                () -> context.getApplicationContext()
                        .getHotelService()
                        .deletePhoneNumber(
                                selected.hotelId(),
                                selected.phoneNumber()),

                "Phone number deleted."
        );
    }

    /**
     * Validates a submitted phone number.
     *
     * @param field the phone input
     * @return the validated phone number
     */
    private String collectPhone(TextField field) {

        String phone = field.getText().trim();

        ValidationUtils.requirePhoneNumber(phone);

        return phone;
    }
}