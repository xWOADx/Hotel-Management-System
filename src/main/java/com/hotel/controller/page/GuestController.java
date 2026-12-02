package com.hotel.controller.page;

import com.hotel.gui.GuiContext;
import com.hotel.gui.component.GuestDetailsPane;
import com.hotel.gui.dialog.GuestForm;
import com.hotel.gui.state.ApplicationData;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.Guest;
import com.hotel.service.GuestService;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Controls guest management and reservation history.
 */
public final class GuestController {

    private final GuiContext context;

    private final ApplicationData data;

    private final GuestService service;

    private final ScrollPane root = new ScrollPane();

    private final VBox content = new VBox(20);

    private final TableView<Guest> table =
            EntityPageSupport.table();

    private final TextField nameSearch =
            EntityPageSupport.field("");

    private final TextField identitySearch =
            EntityPageSupport.field("");

    private final Label recordCount = new Label();

    private final GuestDetailsPane details;

    private long searchVersion;

    /**
     * Constructs the guest management controller.
     *
     * @param context the graphical application context
     */
    public GuestController(GuiContext context) {

        this.context = context;

        data = context.getApplicationData();

        service = context.getApplicationContext()
                .getGuestService();

        details = new GuestDetailsPane(context);

        build();

        displayGuests(data.getGuests());

        data.revisionProperty().addListener(

                (observable, oldValue, newValue) ->

                        refreshRecords()
        );
    }

    /**
     * Builds the guest management page.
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
     * Creates the page heading and CRUD actions.
     *
     * @return the page heading
     */
    private Node createHeader() {

        Label title = new Label("Guest directory");

        title.getStyleClass().add("page-title");

        Label subtitle = new Label(

                "Manage guest profiles and reservation history.");

        subtitle.getStyleClass().add("subtitle");

        VBox heading = new VBox(5, title, subtitle);

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button add = EntityPageSupport.button(

                "+ Add guest", "primary-button");

        Button edit = EntityPageSupport.button(

                "Edit", "secondary-button");

        Button delete = EntityPageSupport.button(

                "Delete", "danger-button");

        add.setOnAction(event -> createGuest());

        edit.setOnAction(event -> editGuest());

        delete.setOnAction(event -> deleteGuest());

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
     * Creates the guest search controls.
     *
     * @return the search toolbar
     */
    private Node createSearchBar() {

        nameSearch.setPromptText("Guest name");

        identitySearch.setPromptText("Identity number");

        HBox.setHgrow(nameSearch, Priority.ALWAYS);

        HBox.setHgrow(identitySearch, Priority.ALWAYS);

        Button search = EntityPageSupport.button(

                "Search", "primary-button");

        Button reset = EntityPageSupport.button(

                "Reset", "secondary-button");

        search.setOnAction(event -> searchGuests());

        nameSearch.setOnAction(event -> searchGuests());

        identitySearch.setOnAction(event -> searchGuests());

        reset.setOnAction(event -> resetSearch());

        recordCount.getStyleClass().add("muted-text");

        HBox toolbar = new HBox(

                10,

                nameSearch,

                identitySearch,

                search,

                reset
        );

        toolbar.setAlignment(Pos.CENTER_LEFT);

        return toolbar;
    }

    /**
     * Configures the guest records table.
     */
    private void configureTable() {

        table.setPrefHeight(340);

        table.getColumns().add(

                EntityPageSupport.column(

                        "ID", Guest::guestId));

        table.getColumns().add(

                EntityPageSupport.column(

                        "First name", Guest::firstName));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Last name", Guest::lastName));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Identity number", Guest::idNumber));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Phone number", Guest::phoneNumber));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Email",

                        guest -> guest.email() == null

                                ? "—"

                                : guest.email()
                ));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Reservations",

                        guest -> countReservations(
                                guest.guestId())
                ));

        table.getSelectionModel()
                .selectedItemProperty().addListener(

                        (observable, oldValue, newValue) ->

                                details.setGuest(newValue)
                );

        table.setRowFactory(view -> {

            TableRow<Guest> row = new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2

                        && !row.isEmpty()

                        && !context.getTaskManager().isBusy()) {

                    table.getSelectionModel()
                            .select(row.getItem());

                    editGuest();
                }
            });

            return row;
        });
    }

    /**
     * Counts all reservations associated with a guest.
     *
     * @param guestId the guest identifier
     * @return the number of associated reservations
     */
    private long countReservations(int guestId) {

        return data.getReservations().stream()

                .filter(reservation ->

                        reservation.guestId() == guestId)

                .count();
    }

    /**
     * Displays the supplied guest records.
     *
     * @param guests the guest records
     */
    private void displayGuests(List<Guest> guests) {

        Guest previous = table.getSelectionModel()
                .getSelectedItem();

        int selectedId = previous == null

                ? -1

                : previous.guestId();

        table.getItems().setAll(guests);

        table.getSelectionModel().clearSelection();

        for (Guest guest : guests) {

            if (guest.guestId() == selectedId) {

                table.getSelectionModel().select(guest);

                break;
            }
        }

        details.setGuest(

                table.getSelectionModel()
                        .getSelectedItem());

        table.refresh();

        recordCount.setText(
                guests.size() + " guest(s)");
    }

    /**
     * Refreshes the displayed guest records.
     */
    private void refreshRecords() {

        if (nameSearch.getText().isBlank()

                && identitySearch.getText().isBlank()) {

            ++searchVersion;

            displayGuests(data.getGuests());

        } else {

            searchGuests();
        }
    }

    /**
     * Searches guest records using the database service.
     */
    private void searchGuests() {

        String name = nameSearch.getText().trim();

        String identity = identitySearch.getText().trim();

        long version = ++searchVersion;

        if (name.isEmpty() && identity.isEmpty()) {

            displayGuests(data.getGuests());

            return;
        }

        context.getTaskManager().execute(

                () -> service.search(name, identity),

                guests -> {

                    if (version == searchVersion) {

                        displayGuests(guests);
                    }
                },

                error -> {

                    if (version == searchVersion) {

                        context.getNotificationManager()
                                .error(
                                        "Unable to search guest records.");
                    }
                }
        );
    }

    /**
     * Clears all guest search filters.
     */
    private void resetSearch() {

        nameSearch.clear();

        identitySearch.clear();

        ++searchVersion;

        displayGuests(data.getGuests());
    }

    /**
     * Displays the guest registration form.
     */
    private void createGuest() {

        GuestForm form = new GuestForm(null);

        context.getDialogManager().showForm(

                "Register guest",

                form,

                580,

                form::collect

        ).ifPresent(guest ->

                EntityPageSupport.mutate(

                        context,

                        () -> service.create(guest),

                        "Guest registered successfully."
                ));
    }

    /**
     * Displays the selected guest's editing form.
     */
    private void editGuest() {

        Guest selected = table.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            return;
        }

        GuestForm form = new GuestForm(selected);

        context.getDialogManager().showForm(

                "Edit guest",

                form,

                580,

                form::collect

        ).ifPresent(guest ->

                EntityPageSupport.mutate(

                        context,

                        () -> service.update(guest),

                        "Guest updated successfully."
                ));
    }

    /**
     * Deletes the selected guest after confirmation.
     */
    private void deleteGuest() {

        Guest selected = table.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            return;
        }

        if (countReservations(selected.guestId()) > 0) {

            context.getNotificationManager().warning(

                    "Guests with associated reservations "
                            + "cannot be deleted.");

            return;
        }

        boolean confirmed =
                context.getDialogManager().confirmDelete(

                        "Delete guest?",

                        "Delete "

                                + selected.firstName()

                                + " "

                                + selected.lastName()

                                + "? This action cannot be undone."
                );

        if (!confirmed) {

            return;
        }

        EntityPageSupport.mutate(

                context,

                () -> service.delete(selected.guestId()),

                "Guest deleted successfully."
        );
    }

    /**
     * Returns the guest management page.
     *
     * @return the page root
     */
    public Node getRoot() {

        return root;
    }
}