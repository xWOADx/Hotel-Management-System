package com.hotel.gui.dialog;

import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.*;
import com.hotel.util.ValidationUtils;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.util.List;

/**
 * Provides the room creation and editing form.
 */
public final class RoomForm extends VBox {

    private final Room existingRoom;

    private final List<RoomType> roomTypes;

    private final ComboBox<Hotel> hotel =
            new ComboBox<>();

    private final ComboBox<RoomType> roomType =
            new ComboBox<>();

    private final ComboBox<OperationalStatus> status =
            new ComboBox<>();

    private final TextField roomNumber;

    private final TextField floor;

    /**
     * Constructs a room form.
     *
     * @param existingRoom the existing room, or null for creation
     * @param hotels the available hotels
     * @param roomTypes the available room types
     */
    public RoomForm(
            Room existingRoom,
            List<Hotel> hotels,
            List<RoomType> roomTypes) {

        this.existingRoom = existingRoom;

        this.roomTypes = List.copyOf(roomTypes);

        roomNumber = EntityPageSupport.field(
                existingRoom == null
                        ? "" : existingRoom.roomNumber());

        floor = EntityPageSupport.field(
                existingRoom == null
                        ? "" : String.valueOf(existingRoom.floor()));

        configureSelectors(hotels);

        build();
    }

    /**
     * Configures the hotel, room type and status selectors.
     *
     * @param hotels the available hotels
     */
    private void configureSelectors(List<Hotel> hotels) {

        hotel.getItems().setAll(hotels);

        hotel.setPromptText("Select a hotel");

        hotel.setMaxWidth(Double.MAX_VALUE);

        hotel.setConverter(new StringConverter<>() {

            /**
             * Formats a hotel for display.
             */
            @Override
            public String toString(Hotel value) {

                return value == null
                        ? ""
                        : value.name() + " — " + value.city();
            }

            /**
             * Converts editable text into a hotel.
             */
            @Override
            public Hotel fromString(String text) {

                return null;
            }
        });

        roomType.setPromptText("Select a room type");

        roomType.setMaxWidth(Double.MAX_VALUE);

        roomType.setConverter(new StringConverter<>() {

            /**
             * Formats a room type for display.
             */
            @Override
            public String toString(RoomType value) {

                return value == null
                        ? ""
                        : value.typeName();
            }

            /**
             * Converts editable text into a room type.
             */
            @Override
            public RoomType fromString(String text) {

                return null;
            }
        });

        roomType.disableProperty().bind(
                hotel.valueProperty().isNull());

        hotel.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        updateRoomTypes());

        status.getItems().setAll(
                OperationalStatus.values());

        status.setMaxWidth(Double.MAX_VALUE);

        status.setValue(
                existingRoom == null
                        ? OperationalStatus.OPERATIONAL
                        : existingRoom.operationalStatus());

        if (existingRoom != null) {

            hotels.stream()

                    .filter(value ->
                            value.hotelId()
                                    == existingRoom.hotelId())

                    .findFirst()

                    .ifPresent(hotel::setValue);

            roomType.getItems().stream()

                    .filter(value ->
                            value.roomTypeId()
                                    == existingRoom.roomTypeId())

                    .findFirst()

                    .ifPresent(roomType::setValue);
        }
    }

    /**
     * Updates room types according to the selected hotel.
     */
    private void updateRoomTypes() {

        roomType.getSelectionModel().clearSelection();

        roomType.setValue(null);

        Hotel selected = hotel.getValue();

        if (selected == null) {

            roomType.getItems().clear();

            return;
        }

        roomType.getItems().setAll(

                roomTypes.stream()

                        .filter(type ->
                                type.hotelId()
                                        == selected.hotelId())

                        .toList()
        );
    }

    /**
     * Builds the room form interface.
     */
    private void build() {

        getStyleClass().add("entity-form");

        setSpacing(16);

        GridPane form = new GridPane();

        form.setHgap(18);

        form.setVgap(14);

        ColumnConstraints labels =
                new ColumnConstraints();

        labels.setMinWidth(140);

        ColumnConstraints inputs =
                new ColumnConstraints();

        inputs.setHgrow(Priority.ALWAYS);

        inputs.setFillWidth(true);

        form.getColumnConstraints().addAll(
                labels, inputs);

        roomNumber.setPromptText("e.g. 204");

        floor.setPromptText("e.g. 2");

        EntityPageSupport.addField(
                form, 0, "Hotel *", hotel);

        EntityPageSupport.addField(
                form, 1, "Room type *", roomType);

        EntityPageSupport.addField(
                form, 2, "Room number *", roomNumber);

        EntityPageSupport.addField(
                form, 3, "Floor *", floor);

        EntityPageSupport.addField(
                form, 4, "Operational status *", status);

        Label hint = new Label(
                "Room numbers must be unique within each hotel.");

        hint.getStyleClass().add("form-hint");

        hint.setWrapText(true);

        Label required = new Label("* Required fields");

        required.getStyleClass().add("form-hint");

        getChildren().addAll(form, hint, required);
    }

    /**
     * Validates and collects the submitted room record.
     *
     * @return the validated room
     */
    public Room collect() {

        Hotel selectedHotel = hotel.getValue();

        RoomType selectedType = roomType.getValue();

        OperationalStatus selectedStatus =
                status.getValue();

        ValidationUtils.requireNonNull(
                selectedHotel, "Hotel");

        ValidationUtils.requireNonNull(
                selectedType, "Room type");

        ValidationUtils.requireNonNull(
                selectedStatus, "Operational status");

        String number = roomNumber.getText().trim();

        ValidationUtils.requireText(
                number, "Room number", 10);

        if (selectedType.hotelId()
                != selectedHotel.hotelId()) {

            throw new IllegalArgumentException(
                    "The room type must belong to the selected hotel.");
        }

        return new Room(

                existingRoom == null
                        ? 0 : existingRoom.roomId(),

                selectedHotel.hotelId(),

                number,

                parseFloor(),

                selectedType.roomTypeId(),

                selectedStatus
        );
    }

    /**
     * Parses and validates the room floor.
     *
     * @return the validated floor number
     */
    private int parseFloor() {

        int value;

        try {

            value = Integer.parseInt(
                    floor.getText().trim());

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Floor must be a valid integer.");
        }

        ValidationUtils.requireRange(

                value,

                "Floor",

                Short.MIN_VALUE,

                Short.MAX_VALUE
        );

        return value;
    }
}