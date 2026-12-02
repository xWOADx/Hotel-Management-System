package com.hotel.controller.page;

import com.hotel.gui.GuiContext;
import com.hotel.gui.component.RoomTypeDetailsPane;
import com.hotel.gui.dialog.RoomTypeForm;
import com.hotel.gui.state.ApplicationData;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.Hotel;
import com.hotel.model.RoomType;
import com.hotel.service.RoomTypeService;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.util.List;

/**
 * Controls room type management and associated records.
 */
public final class RoomTypeController {

    private final GuiContext context;

    private final ApplicationData data;

    private final RoomTypeService service;

    private final ScrollPane root = new ScrollPane();

    private final VBox content = new VBox(20);

    private final TableView<RoomType> table =
            EntityPageSupport.table();

    private final ComboBox<Hotel> hotelFilter =
            new ComboBox<>();

    private final TextField typeSearch =
            EntityPageSupport.field("");

    private final Label recordCount = new Label();

    private final RoomTypeDetailsPane details;

    private long searchVersion;

    private boolean updatingFilter;

    /**
     * Constructs the room type management controller.
     *
     * @param context the graphical application context
     */
    public RoomTypeController(GuiContext context) {

        this.context = context;

        data = context.getApplicationData();

        service = context.getApplicationContext()
                .getRoomTypeService();

        details = new RoomTypeDetailsPane(context);

        build();

        updateHotelFilter();

        displayRoomTypes(data.getRoomTypes());

        data.revisionProperty().addListener(

                (observable, oldValue, newValue) -> {

                    updateHotelFilter();

                    refreshRecords();
                });
    }

    /**
     * Builds the room type management page.
     */
    private void build() {

        root.setContent(content);

        root.setFitToWidth(true);

        root.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER);

        root.getStyleClass().add("entity-scroll");

        content.getStyleClass().add("page-container");

        configureTable();

        VBox tableCard = new VBox(

                14,

                createSearchBar(),

                table,

                recordCount
        );

        tableCard.getStyleClass().add("card");

        content.getChildren().addAll(

                createHeader(),

                tableCard,

                details
        );
    }

    /**
     * Creates the page header and CRUD actions.
     *
     * @return the page header
     */
    private Node createHeader() {

        Label title = new Label("Room categories");

        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Manage room categories, capacity and nightly pricing.");

        subtitle.getStyleClass().add("subtitle");

        VBox heading = new VBox(5, title, subtitle);

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button add = EntityPageSupport.button(

                "+ Add room type", "primary-button");

        Button edit = EntityPageSupport.button(

                "Edit", "secondary-button");

        Button delete = EntityPageSupport.button(

                "Delete", "danger-button");

        add.setOnAction(event -> createRoomType());

        edit.setOnAction(event -> editRoomType());

        delete.setOnAction(event -> deleteRoomType());

        add.disableProperty().bind(
                context.getTaskManager().busyProperty());

        edit.disableProperty().bind(

                table.getSelectionModel()
                        .selectedItemProperty().isNull()

                        .or(context.getTaskManager().busyProperty())
        );

        delete.disableProperty().bind(

                table.getSelectionModel()
                        .selectedItemProperty().isNull()

                        .or(context.getTaskManager().busyProperty())
        );

        context.getAnimationManager()
                .installButtonFeedback(add);

        context.getAnimationManager()
                .installButtonFeedback(edit);

        context.getAnimationManager()
                .installButtonFeedback(delete);

        HBox header = new HBox(

                10, heading, spacer, edit, delete, add);

        header.setAlignment(Pos.CENTER_LEFT);

        return header;
    }

    /**
     * Creates the room type search controls.
     *
     * @return the search toolbar
     */
    private Node createSearchBar() {

        hotelFilter.setPromptText("All hotels");

        hotelFilter.setPrefWidth(230);

        hotelFilter.setConverter(new StringConverter<>() {

            /**
             * Formats a hotel for display.
             */
            @Override
            public String toString(Hotel hotel) {

                return hotel == null

                        ? "All hotels"

                        : hotel.name();
            }

            /**
             * Converts editable text into a hotel.
             */
            @Override
            public Hotel fromString(String text) {

                return null;
            }
        });

        hotelFilter.setOnAction(event -> {

            if (!updatingFilter) {

                searchRoomTypes();
            }
        });

        typeSearch.setPromptText("Room type name");

        HBox.setHgrow(typeSearch, Priority.ALWAYS);

        Button search = EntityPageSupport.button(

                "Search", "primary-button");

        Button reset = EntityPageSupport.button(

                "Reset", "secondary-button");

        search.setOnAction(
                event -> searchRoomTypes());

        typeSearch.setOnAction(
                event -> searchRoomTypes());

        reset.setOnAction(event -> resetSearch());

        recordCount.getStyleClass().add("muted-text");

        HBox toolbar = new HBox(

                10,

                hotelFilter,

                typeSearch,

                search,

                reset
        );

        toolbar.setAlignment(Pos.CENTER_LEFT);

        return toolbar;
    }

    /**
     * Configures the room type records table.
     */
    private void configureTable() {

        table.setPrefHeight(340);

        table.getColumns().add(

                EntityPageSupport.column(

                        "ID", RoomType::roomTypeId));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Hotel",

                        roomType ->
                                resolveHotelName(roomType.hotelId())
                ));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Room type", RoomType::typeName));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Capacity", RoomType::maxOccupancy));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Base price", RoomType::basePrice));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Rooms",

                        roomType -> countRooms(roomType)
                ));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Description", RoomType::description));

        table.getSelectionModel()
                .selectedItemProperty().addListener(

                        (observable, oldValue, newValue) ->

                                details.setRoomType(newValue)
                );

        table.setRowFactory(view -> {

            TableRow<RoomType> row = new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2

                        && !row.isEmpty()

                        && !context.getTaskManager().isBusy()) {

                    table.getSelectionModel()
                            .select(row.getItem());

                    editRoomType();
                }
            });

            return row;
        });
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
     * Counts all rooms associated with a room type.
     *
     * @param roomType the room type
     * @return the number of associated rooms
     */
    private long countRooms(RoomType roomType) {

        return data.getRooms().stream()

                .filter(room ->

                        room.roomTypeId()
                                == roomType.roomTypeId()

                                && room.hotelId()
                                == roomType.hotelId())

                .count();
    }

    /**
     * Updates the available hotel filter options.
     */
    private void updateHotelFilter() {

        Hotel previous = hotelFilter.getValue();

        updatingFilter = true;

        try {

            hotelFilter.getItems().setAll(
                    data.getHotels());

            Hotel selected = previous == null

                    ? null

                    : data.getHotels().stream()

                    .filter(hotel ->

                            hotel.hotelId()
                                    == previous.hotelId())

                    .findFirst()

                    .orElse(null);

            hotelFilter.setValue(selected);

        } finally {

            updatingFilter = false;
        }
    }

    /**
     * Displays the supplied room type records.
     *
     * @param roomTypes the room type records
     */
    private void displayRoomTypes(
            List<RoomType> roomTypes) {

        RoomType previous = table.getSelectionModel()
                .getSelectedItem();

        int selectedId = previous == null

                ? -1

                : previous.roomTypeId();

        table.getItems().setAll(roomTypes);

        table.getSelectionModel().clearSelection();

        for (RoomType roomType : roomTypes) {

            if (roomType.roomTypeId() == selectedId) {

                table.getSelectionModel().select(roomType);

                break;
            }
        }

        details.setRoomType(

                table.getSelectionModel()
                        .getSelectedItem());

        table.refresh();

        recordCount.setText(

                roomTypes.size() + " room type(s)");
    }

    /**
     * Refreshes the displayed room types.
     */
    private void refreshRecords() {

        if (hotelFilter.getValue() == null

                && typeSearch.getText().isBlank()) {

            ++searchVersion;

            displayRoomTypes(data.getRoomTypes());

        } else {

            searchRoomTypes();
        }
    }

    /**
     * Searches room types using the database service.
     */
    private void searchRoomTypes() {

        Hotel selectedHotel = hotelFilter.getValue();

        Integer hotelId = selectedHotel == null

                ? null

                : selectedHotel.hotelId();

        String typeName = typeSearch.getText().trim();

        long version = ++searchVersion;

        if (hotelId == null && typeName.isEmpty()) {

            displayRoomTypes(data.getRoomTypes());

            return;
        }

        context.getTaskManager().execute(

                () -> service.search(hotelId, typeName),

                roomTypes -> {

                    if (version == searchVersion) {

                        displayRoomTypes(roomTypes);
                    }
                },

                error -> {

                    if (version == searchVersion) {

                        context.getNotificationManager()
                                .error(
                                        "Unable to search room types.");
                    }
                }
        );
    }

    /**
     * Clears all active search filters.
     */
    private void resetSearch() {

        updatingFilter = true;

        try {

            hotelFilter.getSelectionModel()
                    .clearSelection();

            hotelFilter.setValue(null);

            typeSearch.clear();

        } finally {

            updatingFilter = false;
        }

        ++searchVersion;

        displayRoomTypes(data.getRoomTypes());
    }

    /**
     * Displays the room type creation form.
     */
    private void createRoomType() {

        if (data.getHotels().isEmpty()) {

            context.getNotificationManager().warning(

                    "Create a hotel before adding room types.");

            return;
        }

        RoomTypeForm form = new RoomTypeForm(

                null,

                data.getHotels()
        );

        context.getDialogManager().showForm(

                "Create room type",

                form,

                580,

                form::collect

        ).ifPresent(roomType ->

                EntityPageSupport.mutate(

                        context,

                        () -> service.create(roomType),

                        "Room type created successfully."
                ));
    }

    /**
     * Displays the selected room type editing form.
     */
    private void editRoomType() {

        RoomType selected = table.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            return;
        }

        RoomTypeForm form = new RoomTypeForm(

                selected,

                data.getHotels()
        );

        context.getDialogManager().showForm(

                "Edit room type",

                form,

                580,

                form::collect

        ).ifPresent(roomType ->

                EntityPageSupport.mutate(

                        context,

                        () -> service.update(roomType),

                        "Room type updated successfully."
                ));
    }

    /**
     * Deletes the selected room type after confirmation.
     */
    private void deleteRoomType() {

        RoomType selected = table.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            return;
        }

        if (countRooms(selected) > 0) {

            context.getNotificationManager().warning(

                    "This room type cannot be deleted "
                            + "while rooms are associated with it.");

            return;
        }

        boolean confirmed =
                context.getDialogManager().confirmDelete(

                        "Delete room type?",

                        "Delete " + selected.typeName()
                                + "? This action cannot be undone."
                );

        if (!confirmed) {

            return;
        }

        EntityPageSupport.mutate(

                context,

                () -> service.delete(selected.roomTypeId()),

                "Room type deleted successfully."
        );
    }

    /**
     * Returns the room type management page.
     *
     * @return the page root
     */
    public Node getRoot() {

        return root;
    }
}