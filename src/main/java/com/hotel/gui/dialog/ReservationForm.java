package com.hotel.gui.dialog;

import com.hotel.gui.GuiContext;
import com.hotel.gui.state.ApplicationData;
import com.hotel.gui.state.ReservationDraft;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.*;
import com.hotel.util.ValidationUtils;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.function.Function;

/**
 * Provides the reservation creation and editing form.
 */
public final class ReservationForm extends VBox {

    private final GuiContext context;

    private final ApplicationData data;

    private final Reservation existing;

    private final ComboBox<Guest> guest =
            new ComboBox<>();

    private final ComboBox<Hotel> hotel =
            new ComboBox<>();

    private final DatePicker checkIn =
            new DatePicker(LocalDate.now());

    private final DatePicker checkOut =
            new DatePicker(LocalDate.now().plusDays(1));

    private final TextField adults =
            EntityPageSupport.field("1");

    private final TextField children =
            EntityPageSupport.field("0");

    private final TableView<ReservationRoom> assignments =
            EntityPageSupport.table();

    private final Label totalCost = new Label();

    private final Label totalNights = new Label();

    private final Label totalCapacity = new Label();

    private final Label availabilityMessage = new Label();

    private boolean loadingAvailability;

    private long criteriaVersion;

    /**
     * Constructs a reservation form.
     *
     * @param context the graphical application context
     * @param existing the existing reservation, or null
     */
    public ReservationForm(
            GuiContext context,
            Reservation existing) {

        this.context = context;

        this.existing = existing;

        data = context.getApplicationData();

        configureSelectors();

        configureDates();

        configureAssignmentTable();

        populateExisting();

        build();

        updateTotals();
    }

    /**
     * Configures the guest and hotel selectors.
     */
    private void configureSelectors() {

        guest.getItems().setAll(data.getGuests());

        hotel.getItems().setAll(data.getHotels());

        configureSelector(

                guest,

                "Select a guest",

                value -> value.firstName()
                        + " " + value.lastName()
                        + " (#" + value.guestId() + ")"
        );

        configureSelector(

                hotel,

                "Select a hotel",

                value -> value.name()
                        + " — " + value.city()
        );

        hotel.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        criteriaChanged());
    }

    /**
     * Configures a non-editable selection control.
     *
     * @param selector the selection control
     * @param prompt the placeholder text
     * @param formatter the display formatter
     * @param <T> the selected value type
     */
    private <T> void configureSelector(
            ComboBox<T> selector,
            String prompt,
            Function<T, String> formatter) {

        selector.setPromptText(prompt);

        selector.setMaxWidth(Double.MAX_VALUE);

        selector.setConverter(new StringConverter<>() {

            /**
             * Formats a selector value.
             */
            @Override
            public String toString(T value) {

                return value == null
                        ? "" : formatter.apply(value);
            }

            /**
             * Converts editable text into a value.
             */
            @Override
            public T fromString(String text) {
                return null;
            }
        });
    }

    /**
     * Configures the reservation date controls.
     */
    private void configureDates() {

        checkIn.setEditable(false);

        checkOut.setEditable(false);

        checkIn.setMaxWidth(Double.MAX_VALUE);

        checkOut.setMaxWidth(Double.MAX_VALUE);

        checkIn.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        criteriaChanged());

        checkOut.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        criteriaChanged());
    }

    /**
     * Invalidates pending availability searches.
     */
    private void criteriaChanged() {

        ++criteriaVersion;

        if (existing == null) {

            assignments.getItems().clear();

            availabilityMessage.setText(
                    "Dates or hotel changed. Select rooms again.");
        }

        updateTotals();
    }

    /**
     * Populates the existing reservation information.
     */
    private void populateExisting() {

        if (existing == null) {
            return;
        }

        data.getGuests().stream()

                .filter(value ->
                        value.guestId() == existing.guestId())

                .findFirst()

                .ifPresent(guest::setValue);

        data.getHotels().stream()

                .filter(value ->
                        value.hotelId() == existing.hotelId())

                .findFirst()

                .ifPresent(hotel::setValue);

        hotel.setDisable(true);

        checkIn.setValue(existing.checkInDate());

        checkOut.setValue(existing.checkOutDate());

        adults.setText(
                String.valueOf(existing.numOfAdults()));

        children.setText(
                String.valueOf(existing.numOfChildren()));

        assignments.getItems().setAll(

                data.getReservationRooms().stream()

                        .filter(value ->
                                value.reservationId()
                                        == existing.reservationId())

                        .toList()
        );
    }

    /**
     * Builds the reservation form interface.
     */
    private void build() {

        getStyleClass().add("entity-form");

        setSpacing(18);

        GridPane form = new GridPane();

        form.setHgap(18);

        form.setVgap(14);

        ColumnConstraints labels =
                new ColumnConstraints();

        labels.setMinWidth(120);

        ColumnConstraints inputs =
                new ColumnConstraints();

        inputs.setHgrow(Priority.ALWAYS);

        form.getColumnConstraints().addAll(
                labels, inputs);

        EntityPageSupport.addField(
                form, 0, "Guest *", guest);

        EntityPageSupport.addField(
                form, 1, "Hotel *", hotel);

        EntityPageSupport.addField(
                form, 2, "Check-in *", checkIn);

        EntityPageSupport.addField(
                form, 3, "Check-out *", checkOut);

        EntityPageSupport.addField(
                form, 4, "Adults *", adults);

        EntityPageSupport.addField(
                form, 5, "Children *", children);

        Label roomHeading = new Label("Room assignments");

        roomHeading.getStyleClass().add("section-title");

        getChildren().addAll(

                form,

                new Separator(),

                roomHeading
        );

        if (existing == null) {

            getChildren().add(createRoomActions());

        } else {

            Label hint = new Label(
                    "Manage existing room assignments "
                            + "from the reservation details panel.");

            hint.setWrapText(true);

            hint.getStyleClass().add("form-hint");

            getChildren().add(hint);
        }

        availabilityMessage.setWrapText(true);

        availabilityMessage.getStyleClass().add("form-hint");

        getChildren().addAll(

                availabilityMessage,

                assignments,

                createCostSummary()
        );
    }

    /**
     * Configures the assigned rooms table.
     */
    private void configureAssignmentTable() {

        assignments.setPrefHeight(190);

        assignments.getColumns().add(

                EntityPageSupport.column(

                        "Room",

                        value -> resolveRoomNumber(value.roomId())
                ));

        assignments.getColumns().add(

                EntityPageSupport.column(

                        "Capacity",

                        value -> resolveCapacity(value.roomId())
                ));

        assignments.getColumns().add(

                EntityPageSupport.column(

                        "Nightly rate",

                        ReservationRoom::nightlyRate
                ));
    }

    /**
     * Creates the initial room assignment controls.
     *
     * @return the room action toolbar
     */
    private HBox createRoomActions() {

        Button add = EntityPageSupport.button(

                "+ Add available room",

                "primary-button"
        );

        Button edit = EntityPageSupport.button(

                "Edit rate",

                "secondary-button"
        );

        Button remove = EntityPageSupport.button(

                "Remove",

                "danger-button"
        );

        add.setOnAction(event -> findAvailableRooms());

        edit.setOnAction(event -> editAssignment());

        remove.setOnAction(event -> removeAssignment());

        add.disableProperty().bind(
                context.getTaskManager().busyProperty());

        edit.disableProperty().bind(

                assignments.getSelectionModel()
                        .selectedItemProperty().isNull()

                        .or(context.getTaskManager().busyProperty())
        );

        remove.disableProperty().bind(

                assignments.getSelectionModel()
                        .selectedItemProperty().isNull()

                        .or(context.getTaskManager().busyProperty())
        );

        HBox actions = new HBox(10, add, edit, remove);

        actions.setAlignment(Pos.CENTER_LEFT);

        return actions;
    }

    /**
     * Retrieves available rooms from the database.
     */
    private void findAvailableRooms() {

        if (loadingAvailability) {
            return;
        }

        try {

            ValidationUtils.requireNonNull(
                    hotel.getValue(), "Hotel");

            ValidationUtils.requireDateRange(
                    checkIn.getValue(),
                    checkOut.getValue());

        } catch (RuntimeException e) {

            availabilityMessage.setText(e.getMessage());

            return;
        }

        int hotelId = hotel.getValue().hotelId();

        LocalDate from = checkIn.getValue();

        LocalDate to = checkOut.getValue();

        long version = criteriaVersion;

        loadingAvailability = true;

        availabilityMessage.setText(
                "Checking available rooms...");

        context.getTaskManager().execute(

                () -> context.getApplicationContext()

                        .getRoomService()

                        .findAvailableRooms(hotelId, from, to),

                rooms -> {

                    loadingAvailability = false;

                    if (getScene() == null

                            || getScene().getWindow() == null

                            || !getScene().getWindow().isShowing()

                            || version != criteriaVersion) {

                        return;
                    }

                    List<Room> available = rooms.stream()

                            .filter(room ->
                                    assignments.getItems().stream()

                                            .noneMatch(value ->
                                                    value.roomId()
                                                            == room.roomId()))

                            .toList();

                    showAssignmentForm(available, null);
                },

                error -> {

                    loadingAvailability = false;

                    availabilityMessage.setText(
                            "Unable to retrieve available rooms.");
                }
        );
    }

    /**
     * Displays the room assignment dialog.
     *
     * @param rooms the selectable rooms
     * @param existingAssignment the assignment being edited
     */
    private void showAssignmentForm(
            List<Room> rooms,
            ReservationRoom existingAssignment) {

        if (rooms.isEmpty()) {

            availabilityMessage.setText(
                    "No additional rooms are available.");

            return;
        }

        ReservationRoomForm form = new ReservationRoomForm(

                0,

                rooms,

                data.getRoomTypes(),

                existingAssignment
        );

        Dialog<ReservationRoom> dialog = new Dialog<>();

        dialog.initOwner(getScene().getWindow());

        dialog.setTitle(

                existingAssignment == null

                        ? "Assign room"

                        : "Update nightly rate");

        dialog.getDialogPane().setContent(form);

        dialog.getDialogPane().getButtonTypes().addAll(

                ButtonType.OK,

                ButtonType.CANCEL
        );

        NodeValidation.install(dialog, form::collect);

        context.getThemeManager().registerScene(
                dialog.getDialogPane().getScene());

        dialog.showAndWait().ifPresent(value -> {

            if (existingAssignment != null) {

                assignments.getItems().remove(
                        existingAssignment);
            }

            assignments.getItems().add(value);

            availabilityMessage.setText("");

            updateTotals();
        });
    }

    /**
     * Edits the selected draft room assignment.
     */
    private void editAssignment() {

        ReservationRoom selected =
                assignments.getSelectionModel().getSelectedItem();

        if (selected == null) {
            return;
        }

        List<Room> rooms = data.getRooms().stream()

                .filter(room ->
                        room.roomId() == selected.roomId())

                .toList();

        showAssignmentForm(rooms, selected);
    }

    /**
     * Removes the selected draft room assignment.
     */
    private void removeAssignment() {

        ReservationRoom selected =
                assignments.getSelectionModel().getSelectedItem();

        if (selected != null) {

            assignments.getItems().remove(selected);

            updateTotals();
        }
    }

    /**
     * Resolves a room number.
     *
     * @param roomId the room identifier
     * @return the room number
     */
    private String resolveRoomNumber(int roomId) {

        return data.getRooms().stream()

                .filter(room -> room.roomId() == roomId)

                .map(Room::roomNumber)

                .findFirst()

                .orElse("#" + roomId);
    }

    /**
     * Resolves the capacity of a room.
     *
     * @param roomId the room identifier
     * @return the maximum room occupancy
     */
    private int resolveCapacity(int roomId) {

        return data.getRooms().stream()

                .filter(room -> room.roomId() == roomId)

                .findFirst()

                .flatMap(room -> data.getRoomTypes().stream()

                        .filter(type ->
                                type.roomTypeId() == room.roomTypeId())

                        .findFirst())

                .map(RoomType::maxOccupancy)

                .orElse(0);
    }

    /**
     * Creates the reservation cost summary.
     *
     * @return the summary container
     */
    private HBox createCostSummary() {

        return new HBox(

                12,

                metric("Total nights", totalNights),

                metric("Room capacity", totalCapacity),

                metric("Estimated total", totalCost)
        );
    }

    /**
     * Creates a summary metric.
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
     * Recalculates the reservation duration and estimated cost.
     */
    private void updateTotals() {

        long nights = 0;

        if (checkIn.getValue() != null

                && checkOut.getValue() != null) {

            nights = Math.max(0, ChronoUnit.DAYS.between(

                    checkIn.getValue(),

                    checkOut.getValue()
            ));
        }

        BigDecimal nightlyTotal = assignments.getItems()

                .stream()

                .map(ReservationRoom::nightlyRate)

                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int capacity = assignments.getItems()

                .stream()

                .mapToInt(value ->
                        resolveCapacity(value.roomId()))

                .sum();

        totalNights.setText(String.valueOf(nights));

        totalCapacity.setText(String.valueOf(capacity));

        totalCost.setText(

                nightlyTotal.multiply(

                        BigDecimal.valueOf(nights)

                ).toPlainString());
    }

    /**
     * Parses and validates a guest count.
     *
     * @param field the input field
     * @param name the field name
     * @param minimum the minimum accepted count
     * @return the validated count
     */
    private int parseCount(
            TextField field,
            String name,
            int minimum) {

        int value;

        try {

            value = Integer.parseInt(
                    field.getText().trim());

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    name + " must be an integer.");
        }

        ValidationUtils.requireRange(
                value, name, minimum, 255);

        return value;
    }

    /**
     * Validates and collects the reservation submission.
     *
     * @return the reservation draft
     */
    public ReservationDraft collect() {

        if (loadingAvailability) {

            throw new IllegalStateException(
                    "Wait for the availability search to finish.");
        }

        ValidationUtils.requireNonNull(
                guest.getValue(), "Guest");

        ValidationUtils.requireNonNull(
                hotel.getValue(), "Hotel");

        ValidationUtils.requireDateRange(
                checkIn.getValue(),
                checkOut.getValue());

        int adultCount = parseCount(adults, "Adults", 1);

        int childCount = parseCount(children, "Children", 0);

        if (assignments.getItems().isEmpty()) {

            throw new IllegalArgumentException(
                    "A reservation must contain at least one room.");
        }

        int capacity = assignments.getItems().stream()

                .mapToInt(value ->
                        resolveCapacity(value.roomId()))

                .sum();

        if (adultCount + childCount > capacity) {

            throw new IllegalArgumentException(
                    "The selected rooms have insufficient capacity.");
        }

        Reservation reservation = new Reservation(

                existing == null
                        ? 0 : existing.reservationId(),

                guest.getValue().guestId(),

                checkIn.getValue(),

                checkOut.getValue(),

                existing == null
                        ? ReservationStatus.CONFIRMED
                        : existing.status(),

                hotel.getValue().hotelId(),

                existing == null
                        ? null : existing.reservationDate(),

                adultCount,

                childCount
        );

        return new ReservationDraft(

                reservation,

                assignments.getItems()
        );
    }
}