package com.hotel.controller.page;

import com.hotel.gui.GuiContext;
import com.hotel.gui.component.RoomDetailsPane;
import com.hotel.gui.dialog.RoomAvailabilityForm;
import com.hotel.gui.dialog.RoomForm;
import com.hotel.gui.state.ApplicationData;
import com.hotel.gui.state.RoomAvailabilityCriteria;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.*;
import com.hotel.service.RoomService;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.util.List;
import java.util.function.Function;

/**
 * Controls room management, searching and availability.
 */
public final class RoomController {

    private final GuiContext context;

    private final ApplicationData data;

    private final RoomService service;

    private final ScrollPane root = new ScrollPane();

    private final VBox content = new VBox(20);

    private final TableView<Room> table =
            EntityPageSupport.table();

    private final ComboBox<Hotel> hotelFilter =
            new ComboBox<>();

    private final ComboBox<RoomType> typeFilter =
            new ComboBox<>();

    private final ComboBox<OperationalStatus> statusFilter =
            new ComboBox<>();

    private final TextField numberSearch =
            EntityPageSupport.field("");

    private final Label recordCount = new Label();

    private final Label searchMode = new Label();

    private final Label operationalCount = new Label();

    private final Label maintenanceCount = new Label();

    private final Label unavailableCount = new Label();

    private final RoomDetailsPane details;

    private RoomAvailabilityCriteria availabilityCriteria;

    private long searchVersion;

    private boolean updatingFilters;

    /**
     * Constructs the room management controller.
     *
     * @param context the graphical application context
     */
    public RoomController(GuiContext context) {

        this.context = context;

        data = context.getApplicationData();

        service = context.getApplicationContext()
                .getRoomService();

        details = new RoomDetailsPane(context);

        build();

        updateFilters();

        updateSummary();

        displayRooms(data.getRooms());

        data.revisionProperty().addListener(

                (observable, oldValue, newValue) -> {

                    updateFilters();

                    updateSummary();

                    refreshRecords();
                });
    }

    /**
     * Builds the room management interface.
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

                searchMode,

                table,

                recordCount
        );

        tableCard.getStyleClass().add("card");

        content.getChildren().addAll(

                createHeader(),

                createSummary(),

                tableCard,

                details
        );
    }

    /**
     * Creates the page heading and CRUD actions.
     *
     * @return the page heading
     */
    private Node createHeader() {

        Label title = new Label("Room inventory");

        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Manage rooms and accommodation availability.");

        subtitle.getStyleClass().add("subtitle");

        VBox heading = new VBox(5, title, subtitle);

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button add = EntityPageSupport.button(
                "+ Add room", "primary-button");

        Button edit = EntityPageSupport.button(
                "Edit", "secondary-button");

        Button delete = EntityPageSupport.button(
                "Delete", "danger-button");

        add.setOnAction(event -> createRoom());

        edit.setOnAction(event -> editRoom());

        delete.setOnAction(event -> deleteRoom());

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
     * Creates the operational status summary.
     *
     * @return the summary container
     */
    private HBox createSummary() {

        return new HBox(

                16,

                summaryCard(

                        "Operational rooms",

                        operationalCount,

                        "room-operational-value"),

                summaryCard(

                        "Under maintenance",

                        maintenanceCount,

                        "room-maintenance-value"),

                summaryCard(

                        "Out of service",

                        unavailableCount,

                        "room-unavailable-value")
        );
    }

    /**
     * Creates an operational status summary card.
     *
     * @param name the metric name
     * @param value the metric value
     * @param style the value style
     * @return the summary card
     */
    private VBox summaryCard(
            String name,
            Label value,
            String style) {

        Label title = new Label(name);

        title.getStyleClass().add("muted-text");

        value.getStyleClass().addAll(
                "stat-value", style);

        VBox card = new VBox(8, title, value);

        card.getStyleClass().add("card");

        card.setMaxWidth(Double.MAX_VALUE);

        card.setPrefWidth(0);

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    /**
     * Updates the global operational status counts.
     */
    private void updateSummary() {

        operationalCount.setText(

                String.valueOf(countStatus(
                        OperationalStatus.OPERATIONAL)));

        maintenanceCount.setText(

                String.valueOf(countStatus(
                        OperationalStatus.MAINTENANCE)));

        unavailableCount.setText(

                String.valueOf(countStatus(
                        OperationalStatus.OUT_OF_SERVICE)));
    }

    /**
     * Counts rooms with the specified operational status.
     *
     * @param status the operational status
     * @return the number of matching rooms
     */
    private long countStatus(OperationalStatus status) {

        return data.getRooms().stream()

                .filter(room ->
                        room.operationalStatus() == status)

                .count();
    }

    /**
     * Creates the room search and availability controls.
     *
     * @return the search controls
     */
    private VBox createSearchBar() {

        configureSelector(

                hotelFilter,

                "All hotels",

                Hotel::name
        );

        configureSelector(

                typeFilter,

                "All room types",

                RoomType::typeName
        );

        configureSelector(

                statusFilter,

                "All statuses",

                value -> value.name().replace('_', ' ')
        );

        statusFilter.getItems().setAll(
                OperationalStatus.values());

        hotelFilter.setOnAction(event -> {

            if (!updatingFilters) {

                updatingFilters = true;

                try {

                    updateTypeFilter();

                } finally {

                    updatingFilters = false;
                }

                searchRooms();
            }
        });

        typeFilter.setOnAction(event -> {

            if (!updatingFilters) {

                searchRooms();
            }
        });

        statusFilter.setOnAction(event -> {

            if (!updatingFilters) {

                searchRooms();
            }
        });

        numberSearch.setPromptText("Room number");

        numberSearch.setOnAction(
                event -> searchRooms());

        Button search = EntityPageSupport.button(
                "Search", "primary-button");

        Button reset = EntityPageSupport.button(
                "Reset", "secondary-button");

        Button availability = EntityPageSupport.button(

                "Find available rooms",

                "secondary-button"
        );

        search.setOnAction(event -> searchRooms());

        reset.setOnAction(event -> resetSearch());

        availability.setOnAction(
                event -> showAvailabilityForm());

        HBox.setHgrow(numberSearch, Priority.ALWAYS);

        FlowPane filters = new FlowPane(

                10, 10,

                hotelFilter,

                typeFilter,

                statusFilter
        );

        HBox actions = new HBox(

                10,

                numberSearch,

                search,

                reset,

                availability
        );

        actions.setAlignment(Pos.CENTER_LEFT);

        recordCount.getStyleClass().add("muted-text");

        searchMode.getStyleClass().add("muted-text");

        searchMode.setWrapText(true);

        return new VBox(12, filters, actions);
    }

    /**
     * Configures a non-editable filter selector.
     *
     * @param selector the selector
     * @param prompt the default prompt
     * @param formatter the value formatter
     * @param <T> the selector value type
     */
    private <T> void configureSelector(

            ComboBox<T> selector,

            String prompt,

            Function<T, String> formatter) {

        selector.setPromptText(prompt);

        selector.setPrefWidth(210);

        selector.setConverter(new StringConverter<>() {

            /**
             * Formats a selector value.
             */
            @Override
            public String toString(T value) {

                return value == null
                        ? prompt
                        : formatter.apply(value);
            }

            /**
             * Converts editable text into a selector value.
             */
            @Override
            public T fromString(String text) {

                return null;
            }
        });
    }

    /**
     * Configures the room records table.
     */
    private void configureTable() {

        table.setPrefHeight(340);

        table.getColumns().add(

                EntityPageSupport.column(
                        "ID", Room::roomId));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Hotel",

                        room -> resolveHotelName(room.hotelId())
                ));

        table.getColumns().add(

                EntityPageSupport.column(
                        "Room number", Room::roomNumber));

        table.getColumns().add(

                EntityPageSupport.column(
                        "Floor", Room::floor));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Room type",

                        room -> resolveTypeName(room.roomTypeId())
                ));

        table.getColumns().add(createStatusColumn());

        table.getSelectionModel()
                .selectedItemProperty().addListener(

                        (observable, oldValue, newValue) ->

                                details.setRoom(newValue)
                );

        table.setRowFactory(view -> {

            TableRow<Room> row = new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2

                        && !row.isEmpty()

                        && !context.getTaskManager().isBusy()) {

                    table.getSelectionModel()
                            .select(row.getItem());

                    editRoom();
                }
            });

            return row;
        });
    }

    /**
     * Creates the styled operational status column.
     *
     * @return the status column
     */
    private TableColumn<Room, OperationalStatus>
    createStatusColumn() {

        TableColumn<Room, OperationalStatus> column =

                EntityPageSupport.column(

                        "Operational status",

                        Room::operationalStatus
                );

        column.setCellFactory(view -> new TableCell<>() {

            private final Label badge = new Label();

            /**
             * Updates the operational status badge.
             */
            @Override
            protected void updateItem(

                    OperationalStatus value,

                    boolean empty) {

                super.updateItem(value, empty);

                setText(null);

                if (empty || value == null) {

                    setGraphic(null);

                    return;
                }

                badge.setText(
                        value.name().replace('_', ' '));

                badge.getStyleClass().setAll(

                        "label",

                        "status-badge",

                        switch (value) {

                            case OPERATIONAL -> "status-success";

                            case MAINTENANCE -> "status-warning";

                            case OUT_OF_SERVICE -> "status-danger";
                        }
                );

                setGraphic(badge);
            }
        });

        column.setMinWidth(150);

        return column;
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
     * Resolves a room type identifier to its name.
     *
     * @param typeId the room type identifier
     * @return the room type name
     */
    private String resolveTypeName(int typeId) {

        return data.getRoomTypes().stream()

                .filter(type ->
                        type.roomTypeId() == typeId)

                .map(RoomType::typeName)

                .findFirst()

                .orElse("#" + typeId);
    }

    /**
     * Updates the hotel and room type filters.
     */
    private void updateFilters() {

        Hotel previous = hotelFilter.getValue();

        updatingFilters = true;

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

            updateTypeFilter();

        } finally {

            updatingFilters = false;
        }
    }

    /**
     * Updates the room types belonging to the selected hotel.
     */
    private void updateTypeFilter() {

        RoomType previous = typeFilter.getValue();

        Hotel selectedHotel = hotelFilter.getValue();

        List<RoomType> types = data.getRoomTypes().stream()

                .filter(type ->

                        selectedHotel == null

                                || type.hotelId()
                                == selectedHotel.hotelId())

                .toList();

        typeFilter.getItems().setAll(types);

        RoomType selected = previous == null

                ? null

                : types.stream()

                .filter(type ->
                        type.roomTypeId()
                                == previous.roomTypeId())

                .findFirst()

                .orElse(null);

        typeFilter.setValue(selected);
    }

    /**
     * Displays the supplied room records.
     *
     * @param rooms the room records
     */
    private void displayRooms(List<Room> rooms) {

        Room previous = table.getSelectionModel()
                .getSelectedItem();

        int selectedId = previous == null

                ? -1 : previous.roomId();

        table.getItems().setAll(rooms);

        table.getSelectionModel().clearSelection();

        for (Room room : rooms) {

            if (room.roomId() == selectedId) {

                table.getSelectionModel().select(room);

                break;
            }
        }

        details.setRoom(

                table.getSelectionModel().getSelectedItem());

        table.refresh();

        recordCount.setText(
                rooms.size() + " room(s)");
    }

    /**
     * Refreshes the current room search mode.
     */
    private void refreshRecords() {

        if (availabilityCriteria != null) {

            findAvailableRooms(availabilityCriteria);

        } else {

            searchRooms();
        }
    }

    /**
     * Searches rooms using the selected filters.
     */
    private void searchRooms() {

        availabilityCriteria = null;

        searchMode.setText("Room inventory");

        Hotel hotel = hotelFilter.getValue();

        RoomType type = typeFilter.getValue();

        Integer hotelId = hotel == null

                ? null : hotel.hotelId();

        Integer typeId = type == null

                ? null : type.roomTypeId();

        OperationalStatus status = statusFilter.getValue();

        String number = numberSearch.getText().trim();

        long version = ++searchVersion;

        if (hotelId == null

                && typeId == null

                && status == null

                && number.isEmpty()) {

            displayRooms(data.getRooms());

            return;
        }

        context.getTaskManager().execute(

                () -> service.search(

                        hotelId,

                        number,

                        typeId,

                        status
                ),

                rooms -> {

                    if (version == searchVersion) {

                        displayRooms(rooms);
                    }
                },

                error -> {

                    if (version == searchVersion) {

                        searchMode.setText(
                                "Search failed — previous results displayed");

                        context.getNotificationManager().error(
                                "Unable to search room records.");
                    }
                }
        );
    }

    /**
     * Clears all search filters.
     */
    private void resetSearch() {

        updatingFilters = true;

        try {

            hotelFilter.setValue(null);

            typeFilter.setValue(null);

            statusFilter.setValue(null);

            numberSearch.clear();

            updateTypeFilter();

        } finally {

            updatingFilters = false;
        }

        searchRooms();
    }

    /**
     * Displays the availability search form.
     */
    private void showAvailabilityForm() {

        if (data.getHotels().isEmpty()) {

            context.getNotificationManager().warning(
                    "No hotels are available.");

            return;
        }

        RoomAvailabilityForm form = new RoomAvailabilityForm(

                data.getHotels(),

                hotelFilter.getValue()
        );

        context.getDialogManager().showForm(

                "Find available rooms",

                form,

                520,

                form::collect

        ).ifPresent(this::findAvailableRooms);
    }

    /**
     * Searches available rooms for the specified date range.
     *
     * @param criteria the availability search criteria
     */
    private void findAvailableRooms(
            RoomAvailabilityCriteria criteria) {

        availabilityCriteria = criteria;

        long version = ++searchVersion;

        searchMode.setText("Checking room availability...");

        context.getTaskManager().execute(

                () -> service.findAvailableRooms(

                        criteria.hotelId(),

                        criteria.checkInDate(),

                        criteria.checkOutDate()
                ),

                rooms -> {

                    if (version != searchVersion) {

                        return;
                    }

                    updatingFilters = true;

                    try {

                        hotelFilter.setValue(

                                data.getHotels().stream()

                                        .filter(hotel ->
                                                hotel.hotelId()
                                                        == criteria.hotelId())

                                        .findFirst()

                                        .orElse(null)
                        );

                        updateTypeFilter();

                        typeFilter.setValue(null);

                        statusFilter.setValue(
                                OperationalStatus.OPERATIONAL);

                        numberSearch.clear();

                    } finally {

                        updatingFilters = false;
                    }

                    displayRooms(rooms);

                    searchMode.setText(

                            "Available rooms • "

                                    + resolveHotelName(criteria.hotelId())

                                    + " • "

                                    + criteria.checkInDate()

                                    + " to "

                                    + criteria.checkOutDate()
                    );
                },

                error -> {

                    if (version == searchVersion) {

                        searchMode.setText(
                                "Availability search failed — previous results displayed");

                        context.getNotificationManager().error(
                                "Unable to check room availability.");
                    }
                }
        );
    }

    /**
     * Displays the room creation form.
     */
    private void createRoom() {

        if (data.getHotels().isEmpty()

                || data.getRoomTypes().isEmpty()) {

            context.getNotificationManager().warning(

                    "Create a hotel and room type before adding rooms.");

            return;
        }

        RoomForm form = new RoomForm(

                null,

                data.getHotels(),

                data.getRoomTypes()
        );

        context.getDialogManager().showForm(

                "Create room",

                form,

                580,

                form::collect

        ).ifPresent(room ->

                EntityPageSupport.mutate(

                        context,

                        () -> service.create(room),

                        "Room created successfully."
                ));
    }

    /**
     * Displays the selected room editing form.
     */
    private void editRoom() {

        Room selected = table.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            return;
        }

        RoomForm form = new RoomForm(

                selected,

                data.getHotels(),

                data.getRoomTypes()
        );

        context.getDialogManager().showForm(

                "Edit room",

                form,

                580,

                form::collect

        ).ifPresent(room ->

                EntityPageSupport.mutate(

                        context,

                        () -> service.update(room),

                        "Room updated successfully."
                ));
    }

    /**
     * Deletes the selected room after confirmation.
     */
    private void deleteRoom() {

        Room selected = table.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            return;
        }

        boolean confirmed =
                context.getDialogManager().confirmDelete(

                        "Delete room?",

                        "Delete room " + selected.roomNumber()

                                + "? Rooms associated with reservations "

                                + "cannot be deleted."
                );

        if (!confirmed) {

            return;
        }

        EntityPageSupport.mutate(

                context,

                () -> service.delete(selected.roomId()),

                "Room deleted successfully."
        );
    }

    /**
     * Returns the room management page.
     *
     * @return the page root
     */
    public Node getRoot() {

        return root;
    }
}