package com.hotel.controller.page;

import com.hotel.gui.GuiContext;
import com.hotel.gui.component.ReservationDetailsPane;
import com.hotel.gui.dialog.ReservationForm;
import com.hotel.gui.state.ApplicationData;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.*;
import com.hotel.service.ReservationService;
import com.hotel.util.ValidationUtils;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.util.List;
import java.util.function.Function;

/**
 * Controls reservation management and lifecycle operations.
 */
public final class ReservationController {

    private final GuiContext context;

    private final ApplicationData data;

    private final ReservationService service;

    private final ScrollPane root = new ScrollPane();

    private final VBox content = new VBox(20);

    private final TableView<Reservation> table =
            EntityPageSupport.table();

    private final ComboBox<Hotel> hotelFilter =
            new ComboBox<>();

    private final ComboBox<Guest> guestFilter =
            new ComboBox<>();

    private final ComboBox<ReservationStatus> statusFilter =
            new ComboBox<>();

    private final DatePicker fromDate =
            new DatePicker();

    private final DatePicker toDate =
            new DatePicker();

    private final Label recordCount = new Label();

    private final Label confirmedCount = new Label();

    private final Label checkedInCount = new Label();

    private final Label completedCount = new Label();

    private final Label cancelledCount = new Label();

    private final ReservationDetailsPane details;

    private final Button edit =
            EntityPageSupport.button(
                    "Edit", "secondary-button");

    private final Button delete =
            EntityPageSupport.button(
                    "Delete", "danger-button");

    private final Button checkIn =
            EntityPageSupport.button(
                    "Check in", "primary-button");

    private final Button checkOut =
            EntityPageSupport.button(
                    "Check out", "primary-button");

    private final Button cancel =
            EntityPageSupport.button(
                    "Cancel reservation", "danger-button");

    private long searchVersion;

    /**
     * Constructs the reservation management controller.
     *
     * @param context the graphical application context
     */
    public ReservationController(GuiContext context) {

        this.context = context;

        data = context.getApplicationData();

        service = context.getApplicationContext()
                .getReservationService();

        details = new ReservationDetailsPane(context);

        build();

        updateFilters();

        updateSummary();

        displayReservations(data.getReservations());

        data.revisionProperty().addListener(

                (observable, oldValue, newValue) -> {

                    updateFilters();

                    updateSummary();

                    searchReservations();
                });

        context.getTaskManager().busyProperty().addListener(

                (observable, oldValue, newValue) ->
                        updateActions());
    }

    /**
     * Builds the reservation management page.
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

                recordCount,

                createLifecycleActions()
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
     * Creates the page heading and CRUD controls.
     *
     * @return the page heading
     */
    private HBox createHeader() {

        Label title = new Label("Reservations");

        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Manage bookings, room assignments and guest stays.");

        subtitle.getStyleClass().add("subtitle");

        VBox heading = new VBox(5, title, subtitle);

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button add = EntityPageSupport.button(

                "+ New reservation",

                "primary-button"
        );

        add.setOnAction(event -> createReservation());

        edit.setOnAction(event -> editReservation());

        delete.setOnAction(event -> deleteReservation());

        add.disableProperty().bind(
                context.getTaskManager().busyProperty());

        HBox header = new HBox(

                10, heading, spacer, edit, delete, add);

        header.setAlignment(Pos.CENTER_LEFT);

        return header;
    }

    /**
     * Creates the reservation status summary.
     *
     * @return the status summary container
     */
    private HBox createSummary() {

        return new HBox(

                12,

                summaryCard("Confirmed", confirmedCount,
                        "reservation-confirmed-value"),

                summaryCard("Checked in", checkedInCount,
                        "reservation-checked-in-value"),

                summaryCard("Completed", completedCount,
                        "reservation-completed-value"),

                summaryCard("Cancelled", cancelledCount,
                        "reservation-cancelled-value")
        );
    }

    /**
     * Creates a status summary card.
     *
     * @param name the status name
     * @param value the status count
     * @param style the CSS style class
     * @return the summary card
     */
    private VBox summaryCard(
            String name,
            Label value,
            String style) {

        Label label = new Label(name);

        label.getStyleClass().add("muted-text");

        value.getStyleClass().addAll(
                "stat-value", style);

        VBox box = new VBox(8, label, value);

        box.getStyleClass().add("card");

        box.setMaxWidth(Double.MAX_VALUE);

        box.setPrefWidth(0);

        HBox.setHgrow(box, Priority.ALWAYS);

        return box;
    }

    /**
     * Updates the global reservation status counts.
     */
    private void updateSummary() {

        confirmedCount.setText(String.valueOf(
                countStatus(ReservationStatus.CONFIRMED)));

        checkedInCount.setText(String.valueOf(
                countStatus(ReservationStatus.CHECKED_IN)));

        completedCount.setText(String.valueOf(
                countStatus(ReservationStatus.COMPLETED)));

        cancelledCount.setText(String.valueOf(
                countStatus(ReservationStatus.CANCELLED)));
    }

    /**
     * Counts reservations with the specified status.
     *
     * @param status the reservation status
     * @return the number of matching reservations
     */
    private long countStatus(ReservationStatus status) {

        return data.getReservations().stream()

                .filter(value -> value.status() == status)

                .count();
    }

    /**
     * Creates the reservation search controls.
     *
     * @return the search container
     */
    private VBox createSearchBar() {

        configureSelector(
                hotelFilter, "All hotels", Hotel::name);

        configureSelector(

                guestFilter,

                "All guests",

                guest -> guest.firstName()
                        + " " + guest.lastName()
                        + " (#" + guest.guestId() + ")"
        );

        configureSelector(

                statusFilter,

                "All statuses",

                status -> status.name().replace('_', ' ')
        );

        statusFilter.getItems().setAll(
                ReservationStatus.values());

        fromDate.setPromptText("From date");

        toDate.setPromptText("To date");

        fromDate.setEditable(false);

        toDate.setEditable(false);

        Button search = EntityPageSupport.button(

                "Search", "primary-button");

        Button reset = EntityPageSupport.button(

                "Reset", "secondary-button");

        search.setOnAction(event -> searchReservations());

        reset.setOnAction(event -> resetSearch());

        recordCount.getStyleClass().add("muted-text");

        FlowPane filters = new FlowPane(

                10, 10,

                hotelFilter,

                guestFilter,

                statusFilter
        );

        FlowPane dates = new FlowPane(

                10, 10,

                fromDate,

                toDate,

                search,

                reset
        );

        return new VBox(12, filters, dates);
    }

    /**
     * Configures a reservation filter selector.
     *
     * @param selector the selection control
     * @param prompt the placeholder text
     * @param formatter the display formatter
     * @param <T> the selector value type
     */
    private <T> void configureSelector(
            ComboBox<T> selector,
            String prompt,
            Function<T, String> formatter) {

        selector.setPromptText(prompt);

        selector.setPrefWidth(220);

        selector.setConverter(new StringConverter<>() {

            /**
             * Formats a filter value.
             */
            @Override
            public String toString(T value) {

                return value == null

                        ? prompt

                        : formatter.apply(value);
            }

            /**
             * Converts editable text into a filter value.
             */
            @Override
            public T fromString(String text) {
                return null;
            }
        });
    }

    /**
     * Creates the reservation lifecycle controls.
     *
     * @return the lifecycle toolbar
     */
    private HBox createLifecycleActions() {

        checkIn.setOnAction(event ->

                changeStatus(ReservationStatus.CHECKED_IN));

        checkOut.setOnAction(event ->

                changeStatus(ReservationStatus.COMPLETED));

        cancel.setOnAction(event -> cancelReservation());

        HBox actions = new HBox(

                10, checkIn, checkOut, cancel);

        actions.setAlignment(Pos.CENTER_LEFT);

        return actions;
    }

    /**
     * Configures the reservation records table.
     */
    private void configureTable() {

        table.setPrefHeight(360);

        table.getColumns().add(

                EntityPageSupport.column(

                        "ID", Reservation::reservationId));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Guest",

                        value -> resolveGuestName(value.guestId())
                ));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Hotel",

                        value -> resolveHotelName(value.hotelId())
                ));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Check-in", Reservation::checkInDate));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Check-out", Reservation::checkOutDate));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Nights", Reservation::numberOfNights));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Guests",

                        value -> value.numOfAdults()
                                + value.numOfChildren()
                ));

        table.getColumns().add(createStatusColumn());

        table.getSelectionModel()

                .selectedItemProperty().addListener(

                        (observable, oldValue, newValue) -> {

                            details.setReservation(newValue);

                            updateActions();
                        });
    }

    /**
     * Creates the styled reservation status column.
     *
     * @return the status column
     */
    private TableColumn<Reservation, ReservationStatus>
    createStatusColumn() {

        TableColumn<Reservation, ReservationStatus> column =

                EntityPageSupport.column(

                        "Status", Reservation::status);

        column.setCellFactory(view -> new TableCell<>() {

            private final Label badge = new Label();

            /**
             * Updates the reservation status badge.
             */
            @Override
            protected void updateItem(
                    ReservationStatus value,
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

                            case CONFIRMED -> "status-info";

                            case CHECKED_IN -> "status-success";

                            case COMPLETED -> "status-neutral";

                            case CANCELLED -> "status-danger";
                        }
                );

                setGraphic(badge);
            }
        });

        column.setMinWidth(125);

        return column;
    }

    /**
     * Resolves a guest identifier to a full name.
     *
     * @param guestId the guest identifier
     * @return the guest name
     */
    private String resolveGuestName(int guestId) {

        return data.getGuests().stream()

                .filter(guest -> guest.guestId() == guestId)

                .map(guest ->
                        guest.firstName() + " " + guest.lastName())

                .findFirst()

                .orElse("#" + guestId);
    }

    /**
     * Resolves a hotel identifier to its name.
     *
     * @param hotelId the hotel identifier
     * @return the hotel name
     */
    private String resolveHotelName(int hotelId) {

        return data.getHotels().stream()

                .filter(hotel -> hotel.hotelId() == hotelId)

                .map(Hotel::name)

                .findFirst()

                .orElse("#" + hotelId);
    }

    /**
     * Refreshes the guest and hotel filter options.
     */
    private void updateFilters() {

        Hotel previousHotel = hotelFilter.getValue();

        Guest previousGuest = guestFilter.getValue();

        hotelFilter.getItems().setAll(data.getHotels());

        guestFilter.getItems().setAll(data.getGuests());

        hotelFilter.setValue(

                previousHotel == null

                        ? null

                        : data.getHotels().stream()

                        .filter(value ->
                                value.hotelId()
                                        == previousHotel.hotelId())

                        .findFirst()

                        .orElse(null));

        guestFilter.setValue(

                previousGuest == null

                        ? null

                        : data.getGuests().stream()

                        .filter(value ->
                                value.guestId()
                                        == previousGuest.guestId())

                        .findFirst()

                        .orElse(null));
    }

    /**
     * Updates the reservation action controls.
     */
    private void updateActions() {

        Reservation selected =
                table.getSelectionModel().getSelectedItem();

        boolean disabled = selected == null

                || context.getTaskManager().isBusy();

        ReservationStatus status = selected == null

                ? null : selected.status();

        edit.setDisable(

                disabled

                        || (status != ReservationStatus.CONFIRMED

                        && status != ReservationStatus.CHECKED_IN));

        delete.setDisable(disabled);

        checkIn.setDisable(

                disabled

                        || status != ReservationStatus.CONFIRMED);

        checkOut.setDisable(

                disabled

                        || status != ReservationStatus.CHECKED_IN);

        cancel.setDisable(

                disabled

                        || status != ReservationStatus.CONFIRMED);
    }

    /**
     * Displays the supplied reservation records.
     *
     * @param reservations the reservation records
     */
    private void displayReservations(
            List<Reservation> reservations) {

        Reservation previous =
                table.getSelectionModel().getSelectedItem();

        int selectedId = previous == null

                ? -1 : previous.reservationId();

        table.getItems().setAll(reservations);

        table.getSelectionModel().clearSelection();

        reservations.stream()

                .filter(value ->
                        value.reservationId() == selectedId)

                .findFirst()

                .ifPresent(value ->
                        table.getSelectionModel().select(value));

        details.setReservation(

                table.getSelectionModel().getSelectedItem());

        table.refresh();

        recordCount.setText(

                reservations.size() + " reservation(s)");

        updateActions();
    }

    /**
     * Searches reservations using the selected filters.
     */
    private void searchReservations() {

        long version = ++searchVersion;

        Integer hotelId = hotelFilter.getValue() == null

                ? null : hotelFilter.getValue().hotelId();

        Integer guestId = guestFilter.getValue() == null

                ? null : guestFilter.getValue().guestId();

        ReservationStatus status = statusFilter.getValue();

        var from = fromDate.getValue();

        var to = toDate.getValue();

        if (from != null && to != null) {

            try {

                ValidationUtils.requireDateRange(from, to);

            } catch (RuntimeException e) {

                context.getNotificationManager().warning(
                        e.getMessage());

                return;
            }
        }

        if (hotelId == null

                && guestId == null

                && status == null

                && from == null

                && to == null) {

            displayReservations(data.getReservations());

            return;
        }

        context.getTaskManager().execute(

                () -> service.search(

                        hotelId,

                        guestId,

                        status,

                        from,

                        to
                ),

                reservations -> {

                    if (version == searchVersion) {

                        displayReservations(reservations);
                    }
                },

                error -> {

                    if (version == searchVersion) {

                        context.getNotificationManager().error(
                                "Unable to search reservations.");
                    }
                }
        );
    }

    /**
     * Clears all reservation search filters.
     */
    private void resetSearch() {

        hotelFilter.setValue(null);

        guestFilter.setValue(null);

        statusFilter.setValue(null);

        fromDate.setValue(null);

        toDate.setValue(null);

        searchReservations();
    }

    /**
     * Displays the reservation creation form.
     */
    private void createReservation() {

        if (data.getHotels().isEmpty()

                || data.getGuests().isEmpty()

                || data.getRooms().isEmpty()) {

            context.getNotificationManager().warning(

                    "Hotels, guests and rooms must exist "
                            + "before creating reservations.");

            return;
        }

        ReservationForm form = new ReservationForm(

                context, null);

        context.getDialogManager().showForm(

                "Create reservation",

                form,

                780,

                form::collect

        ).ifPresent(draft ->

                EntityPageSupport.mutate(

                        context,

                        () -> service.create(

                                draft.reservation(),

                                draft.assignments()
                        ),

                        "Reservation created successfully."
                ));
    }

    /**
     * Displays the selected reservation editing form.
     */
    private void editReservation() {

        Reservation selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            return;
        }

        ReservationForm form = new ReservationForm(

                context, selected);

        context.getDialogManager().showForm(

                "Edit reservation",

                form,

                780,

                form::collect

        ).ifPresent(draft ->

                EntityPageSupport.mutate(

                        context,

                        () -> service.update(draft.reservation()),

                        "Reservation updated successfully."
                ));
    }

    /**
     * Performs a reservation status transition.
     *
     * @param target the requested reservation status
     */
    private void changeStatus(ReservationStatus target) {

        Reservation selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            return;
        }

        String action = target == ReservationStatus.CHECKED_IN

                ? "Check in"

                : "Check out";

        boolean confirmed = context.getDialogManager().confirm(

                action + " guest?",

                "Confirm " + action.toLowerCase()

                        + " for reservation #"

                        + selected.reservationId() + "?"
        );

        if (!confirmed) {
            return;
        }

        Reservation updated = new Reservation(

                selected.reservationId(),

                selected.guestId(),

                selected.checkInDate(),

                selected.checkOutDate(),

                target,

                selected.hotelId(),

                selected.reservationDate(),

                selected.numOfAdults(),

                selected.numOfChildren()
        );

        EntityPageSupport.mutate(

                context,

                () -> service.update(updated),

                action + " completed successfully."
        );
    }

    /**
     * Cancels the selected reservation.
     */
    private void cancelReservation() {

        Reservation selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            return;
        }

        boolean confirmed = context.getDialogManager().confirm(

                "Cancel reservation?",

                "Cancel reservation #"

                        + selected.reservationId()

                        + "? The reservation history will be retained."
        );

        if (confirmed) {

            EntityPageSupport.mutate(

                    context,

                    () -> service.cancel(selected.reservationId()),

                    "Reservation cancelled successfully."
            );
        }
    }

    /**
     * Deletes the selected reservation.
     */
    private void deleteReservation() {

        Reservation selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            return;
        }

        boolean hasPayment = data.getPayments().stream()

                .anyMatch(payment ->
                        payment.reservationId()
                                == selected.reservationId());

        if (hasPayment) {

            context.getNotificationManager().warning(

                    "Remove the associated payment "
                            + "before deleting this reservation.");

            return;
        }

        boolean confirmed =
                context.getDialogManager().confirmDelete(

                        "Delete reservation?",

                        "Permanently delete reservation #"

                                + selected.reservationId()

                                + " and its room associations?"
                );

        if (confirmed) {

            EntityPageSupport.mutate(

                    context,

                    () -> service.delete(selected.reservationId()),

                    "Reservation deleted successfully."
            );
        }
    }

    /**
     * Returns the reservation management page.
     *
     * @return the page root
     */
    public Node getRoot() {
        return root;
    }
}