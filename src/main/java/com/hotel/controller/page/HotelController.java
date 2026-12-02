package com.hotel.controller.page;

import com.hotel.gui.GuiContext;
import com.hotel.gui.component.HotelDetailsPane;
import com.hotel.gui.dialog.HotelForm;
import com.hotel.gui.state.ApplicationData;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.Hotel;
import com.hotel.service.HotelService;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Controls hotel management and hotel-related operations.
 */
public final class HotelController {

    private final GuiContext context;

    private final ApplicationData data;

    private final HotelService service;

    private final ScrollPane root = new ScrollPane();

    private final VBox content = new VBox(20);

    private final TableView<Hotel> table =
            EntityPageSupport.table();

    private final TextField nameSearch =
            EntityPageSupport.field("");

    private final TextField citySearch =
            EntityPageSupport.field("");

    private final Label recordCount = new Label();

    private final HotelDetailsPane details;

    private long searchVersion;

    /**
     * Constructs the hotel management controller.
     *
     * @param context the graphical application context
     */
    public HotelController(GuiContext context) {

        this.context = context;

        this.data = context.getApplicationData();

        this.service = context.getApplicationContext()
                .getHotelService();

        this.details = new HotelDetailsPane(context);

        build();

        displayHotels(data.getHotels());

        data.revisionProperty().addListener(
                (observable, oldValue, newValue) ->
                        refreshRecords());
    }

    /**
     * Builds the hotel management page.
     */
    private void build() {

        content.getStyleClass().add("page-container");

        root.setContent(content);

        root.setFitToWidth(true);

        root.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER);

        root.getStyleClass().add("entity-scroll");

        configureTable();

        VBox tableCard = new VBox(
                14, createSearchBar(), table, recordCount);

        tableCard.getStyleClass().add("card");

        content.getChildren().addAll(

                createHeader(),

                tableCard,

                details
        );
    }

    /**
     * Creates the page heading and CRUD controls.
     *
     * @return the page heading
     */
    private Node createHeader() {

        Label title = new Label("Hotel portfolio");

        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Manage properties and associated hotel records.");

        subtitle.getStyleClass().add("subtitle");

        VBox heading = new VBox(5, title, subtitle);

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button add = EntityPageSupport.button(
                "+ Add hotel", "primary-button");

        Button edit = EntityPageSupport.button(
                "Edit", "secondary-button");

        Button delete = EntityPageSupport.button(
                "Delete", "danger-button");

        add.setOnAction(event -> createHotel());

        edit.setOnAction(event -> editHotel());

        delete.setOnAction(event -> deleteHotel());

        add.disableProperty().bind(
                context.getTaskManager().busyProperty());

        edit.disableProperty().bind(
                table.getSelectionModel()
                        .selectedItemProperty().isNull()
                        .or(context.getTaskManager().busyProperty()));

        delete.disableProperty().bind(
                table.getSelectionModel()
                        .selectedItemProperty().isNull()
                        .or(context.getTaskManager().busyProperty()));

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
     * Creates the hotel search controls.
     *
     * @return the search toolbar
     */
    private Node createSearchBar() {

        nameSearch.setPromptText("Hotel name");

        citySearch.setPromptText("City");

        HBox.setHgrow(nameSearch, Priority.ALWAYS);

        HBox.setHgrow(citySearch, Priority.ALWAYS);

        Button search = EntityPageSupport.button(
                "Search", "primary-button");

        Button reset = EntityPageSupport.button(
                "Reset", "secondary-button");

        search.setOnAction(event -> searchHotels());

        nameSearch.setOnAction(event -> searchHotels());

        citySearch.setOnAction(event -> searchHotels());

        reset.setOnAction(event -> {

            nameSearch.clear();

            citySearch.clear();

            ++searchVersion;

            displayHotels(data.getHotels());
        });

        recordCount.getStyleClass().add("muted-text");

        HBox toolbar = new HBox(

                10, nameSearch, citySearch, search, reset);

        toolbar.setAlignment(Pos.CENTER_LEFT);

        return toolbar;
    }

    /**
     * Configures the hotel records table.
     */
    private void configureTable() {

        table.setPrefHeight(340);

        table.setItems(
                FXCollections.observableArrayList());

        table.getColumns().add(
                EntityPageSupport.column(
                        "ID", Hotel::hotelId));

        table.getColumns().add(
                EntityPageSupport.column(
                        "Hotel name", Hotel::name));

        table.getColumns().add(
                EntityPageSupport.column(
                        "Country", Hotel::country));

        table.getColumns().add(
                EntityPageSupport.column(
                        "Region", Hotel::region));

        table.getColumns().add(
                EntityPageSupport.column(
                        "City", Hotel::city));

        table.getColumns().add(
                EntityPageSupport.column(
                        "Street", Hotel::street));

        table.getColumns().add(
                createRatingColumn());

        table.getSelectionModel()
                .selectedItemProperty().addListener(

                        (observable, oldHotel, newHotel) ->
                                details.setHotel(newHotel));

        table.setRowFactory(view -> {

            TableRow<Hotel> row = new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2
                        && !row.isEmpty()
                        && !context.getTaskManager().isBusy()) {

                    editHotel();
                }
            });

            return row;
        });
    }

    /**
     * Creates the hotel star-rating column.
     *
     * @return the rating column
     */
    private TableColumn<Hotel, Integer> createRatingColumn() {

        TableColumn<Hotel, Integer> column =
                EntityPageSupport.column(
                        "Rating", Hotel::starRating);

        column.setCellFactory(view -> new TableCell<>() {

            /**
             * Updates the displayed rating.
             */
            @Override
            protected void updateItem(
                    Integer rating, boolean empty) {

                super.updateItem(rating, empty);

                getStyleClass().remove("hotel-rating");

                if (empty) {

                    setText(null);

                } else if (rating == null) {

                    setText("Not rated");

                } else {

                    setText("★".repeat(rating));

                    getStyleClass().add("hotel-rating");
                }
            }
        });

        column.setMinWidth(100);

        return column;
    }

    /**
     * Displays the supplied hotel records.
     *
     * @param hotels the records to display
     */
    private void displayHotels(List<Hotel> hotels) {

        Hotel selected = table.getSelectionModel()
                .getSelectedItem();

        int selectedId = selected == null
                ? -1 : selected.hotelId();

        table.getItems().setAll(hotels);

        table.getSelectionModel().clearSelection();

        for (Hotel hotel : hotels) {

            if (hotel.hotelId() == selectedId) {

                table.getSelectionModel().select(hotel);

                break;
            }
        }

        details.setHotel(
                table.getSelectionModel().getSelectedItem());

        recordCount.setText(
                hotels.size() + " hotel(s)");
    }

    /**
     * Refreshes the hotel records after a database reload.
     */
    private void refreshRecords() {

        if (nameSearch.getText().isBlank()
                && citySearch.getText().isBlank()) {

            ++searchVersion;

            displayHotels(data.getHotels());

        } else {

            searchHotels();
        }
    }

    /**
     * Searches hotel records using the database service.
     */
    private void searchHotels() {

        String name = nameSearch.getText().trim();

        String city = citySearch.getText().trim();

        long version = ++searchVersion;

        if (name.isEmpty() && city.isEmpty()) {

            displayHotels(data.getHotels());

            return;
        }

        context.getTaskManager().execute(

                () -> service.search(name, city),

                hotels -> {

                    if (version == searchVersion) {

                        displayHotels(hotels);
                    }
                },

                error -> {

                    if (version == searchVersion) {

                        context.getNotificationManager().error(
                                "Unable to search hotel records.");
                    }
                }
        );
    }

    /**
     * Displays the hotel creation form.
     */
    private void createHotel() {

        HotelForm form = new HotelForm(null);

        context.getDialogManager().showForm(

                "Create hotel",

                form,

                580,

                form::collect

        ).ifPresent(result ->

                EntityPageSupport.mutate(

                        context,

                        () -> service.create(
                                result.hotel(),
                                result.phoneNumbers()),

                        "Hotel created successfully."
                ));
    }

    /**
     * Displays the selected hotel's editing form.
     */
    private void editHotel() {

        Hotel selected = table.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            return;
        }

        HotelForm form = new HotelForm(selected);

        context.getDialogManager().showForm(

                "Edit hotel",

                form,

                580,

                form::collect

        ).ifPresent(result ->

                EntityPageSupport.mutate(

                        context,

                        () -> service.update(result.hotel()),

                        "Hotel updated successfully."
                ));
    }

    /**
     * Deletes the selected hotel after confirmation.
     */
    private void deleteHotel() {

        Hotel selected = table.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            return;
        }

        boolean confirmed =
                context.getDialogManager().confirmDelete(

                        "Delete hotel?",

                        "Delete " + selected.name()
                                + "? Hotels with associated rooms, "
                                + "room types, reservations or employees "
                                + "cannot be deleted."
                );

        if (!confirmed) {

            return;
        }

        EntityPageSupport.mutate(

                context,

                () -> service.delete(selected.hotelId()),

                "Hotel deleted successfully."
        );
    }

    /**
     * Returns the hotel management page.
     *
     * @return the page root
     */
    public Node getRoot() {

        return root;
    }
}