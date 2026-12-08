package com.hotel.gui.component;

import com.hotel.gui.GuiContext;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.Hotel;
import com.hotel.model.Room;
import com.hotel.model.RoomType;
import com.hotel.model.OperationalStatus;
import com.hotel.service.RoomTypeService;

import javafx.concurrent.Task;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Displays room type information and associated records.
 */
public final class RoomTypeDetailsPane extends VBox {

    private final GuiContext context;

    private Task<RoomTypeRelationships> relationshipTask;

    private final Label title = new Label();

    private final Label subtitle = new Label();

    private final Label description = new Label();

    private final Label capacity = new Label();

    private final Label price = new Label();

    private final Label totalRooms = new Label();

    private final Label operationalRooms = new Label();

    private final Label hotelName = new Label();

    private final Label hotelAddress = new Label();

    private final Label hotelRating = new Label();

    private final TableView<Room> rooms =
            EntityPageSupport.table();

    private final TabPane tabs = new TabPane();

    /**
     * Constructs the room type details component.
     *
     * @param context the graphical application context
     */
    public RoomTypeDetailsPane(GuiContext context) {

        this.context = context;

        getStyleClass().add("card");

        setSpacing(16);

        build();

        setRoomType(null);
    }

    /**
     * Builds the details interface.
     */
    private void build() {

        title.getStyleClass().add("section-title");

        subtitle.getStyleClass().add("subtitle");

        description.getStyleClass().add("muted-text");

        description.setWrapText(true);

        configureRoomTable();

        tabs.setTabClosingPolicy(
                TabPane.TabClosingPolicy.UNAVAILABLE);

        tabs.getTabs().addAll(

                new Tab("Overview", createOverview()),

                new Tab("Hotel", createHotelPane()),

                new Tab("Rooms", rooms)
        );

        tabs.setPrefHeight(330);

        getChildren().addAll(

                title,

                subtitle,

                description,

                tabs
        );
    }

    /**
     * Creates the room type overview.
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

        grid.add(
                metric("Maximum occupancy", capacity),
                0, 0);

        grid.add(
                metric("Nightly base price", price),
                1, 0);

        grid.add(
                metric("Associated rooms", totalRooms),
                0, 1);

        grid.add(
                metric("Operational rooms", operationalRooms),
                1, 1);

        return grid;
    }

    /**
     * Creates an overview metric.
     *
     * @param name the metric name
     * @param value the metric value
     * @return the metric container
     */
    private VBox metric(
            String name, Label value) {

        Label label = new Label(name);

        label.getStyleClass().add("muted-text");

        value.getStyleClass().add("stat-value");

        VBox container = new VBox(
                8, label, value);

        container.getStyleClass().add(
                "relationship-metric");

        container.setMaxWidth(Double.MAX_VALUE);

        return container;
    }

    /**
     * Creates the associated hotel information pane.
     *
     * @return the hotel information container
     */
    private VBox createHotelPane() {

        Label heading = new Label("Associated hotel");

        heading.getStyleClass().add("muted-text");

        hotelName.getStyleClass().add("section-title");

        hotelAddress.getStyleClass().add("subtitle");

        hotelAddress.setWrapText(true);

        hotelRating.getStyleClass().add("hotel-rating");

        VBox pane = new VBox(

                12,

                heading,

                hotelName,

                hotelAddress,

                hotelRating
        );

        pane.getStyleClass().add(
                "relationship-pane");

        return pane;
    }

    /**
     * Configures the associated rooms table.
     */
    private void configureRoomTable() {

        rooms.getColumns().add(
                EntityPageSupport.column(
                        "Room ID", Room::roomId));

        rooms.getColumns().add(
                EntityPageSupport.column(
                        "Room number", Room::roomNumber));

        rooms.getColumns().add(
                EntityPageSupport.column(
                        "Floor", Room::floor));

        rooms.getColumns().add(
                EntityPageSupport.column(
                        "Hotel ID", Room::hotelId));

        rooms.getColumns().add(
                EntityPageSupport.column(
                        "Status", Room::operationalStatus));
    }

    /**
     * Displays a room type and retrieves its associated
     * records from the database.
     *
     * @param roomType the selected room type
     */
    public void setRoomType(RoomType roomType) {

        if (relationshipTask != null) {

            relationshipTask.cancel();

            relationshipTask = null;
        }

        clear();

        if (roomType == null) {

            return;
        }

        title.setText(roomType.typeName());

        subtitle.setText(
                "Room type #" + roomType.roomTypeId());

        description.setText(

                roomType.description() == null

                        ? "No description provided."

                        : roomType.description()
        );

        capacity.setText(
                String.valueOf(roomType.maxOccupancy()));

        price.setText(
                roomType.basePrice().toPlainString());

        int id = roomType.roomTypeId();

        RoomTypeService service = context
                .getApplicationContext()
                .getRoomTypeService();

        relationshipTask = context.getTaskManager().execute(

                () -> new RoomTypeRelationships(

                        service.getRooms(id),

                        service.getHotel(id).orElse(null)
                ),

                records -> {

                    relationshipTask = null;

                    rooms.getItems().setAll(records.rooms());

                    totalRooms.setText(
                            String.valueOf(records.rooms().size()));

                    long operational = records.rooms().stream()

                            .filter(room ->
                                    room.operationalStatus()
                                            == OperationalStatus.OPERATIONAL)

                            .count();

                    operationalRooms.setText(
                            String.valueOf(operational));

                    displayHotel(records.hotel());

                    tabs.setDisable(false);
                },

                error -> {

                    relationshipTask = null;

                    String message = error.getMessage();

                    context.getNotificationManager().error(

                            message == null || message.isBlank()

                                    ? "Failed to load room type details."

                                    : message
                    );
                }
        );
    }

    /**
     * Holds the associated records retrieved
     * for a selected room type.
     */
    private record RoomTypeRelationships(

            List<Room> rooms,

            Hotel hotel
    ) {
    }

    /**
     * Displays the parent hotel information.
     *
     * @param hotel the associated hotel
     */
    private void displayHotel(Hotel hotel) {

        if (hotel == null) {

            hotelName.setText("Hotel unavailable");

            hotelAddress.setText("");

            hotelRating.setText("");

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

        hotelRating.setText(

                hotel.starRating() == null

                        ? "Not rated"

                        : "★".repeat(hotel.starRating())
        );
    }

    /**
     * Clears the currently displayed room type.
     */
    private void clear() {

        title.setText("No room type selected");

        subtitle.setText(
                "Select a room type to inspect its details.");

        description.setText("");

        capacity.setText("—");

        price.setText("—");

        totalRooms.setText("—");

        operationalRooms.setText("—");

        hotelName.setText("");

        hotelAddress.setText("");

        hotelRating.setText("");

        rooms.getItems().clear();

        tabs.setDisable(true);
    }
}