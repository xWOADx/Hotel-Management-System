package com.hotel.gui.dialog;

import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.*;
import com.hotel.util.ValidationUtils;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.util.List;

/**
 * Provides a reservation room assignment form.
 */
public final class ReservationRoomForm extends VBox {

    private final int reservationId;

    private final List<RoomType> roomTypes;

    private final ComboBox<Room> room =
            new ComboBox<>();

    private final TextField nightlyRate =
            EntityPageSupport.field("");

    /**
     * Constructs a room assignment form.
     *
     * @param reservationId the reservation identifier
     * @param availableRooms the selectable rooms
     * @param roomTypes the room type records
     * @param existing the existing assignment, or null
     */
    public ReservationRoomForm(
            int reservationId,
            List<Room> availableRooms,
            List<RoomType> roomTypes,
            ReservationRoom existing) {

        this.reservationId = reservationId;

        this.roomTypes = List.copyOf(roomTypes);

        configureRoomSelector(availableRooms);

        if (existing != null) {

            availableRooms.stream()

                    .filter(value ->
                            value.roomId() == existing.roomId())

                    .findFirst()

                    .ifPresent(room::setValue);

            room.setDisable(true);

            nightlyRate.setText(
                    existing.nightlyRate().toPlainString());
        }

        build();
    }

    /**
     * Configures the available room selector.
     *
     * @param availableRooms the available rooms
     */
    private void configureRoomSelector(
            List<Room> availableRooms) {

        room.getItems().setAll(availableRooms);

        room.setPromptText("Select an available room");

        room.setMaxWidth(Double.MAX_VALUE);

        room.setConverter(new StringConverter<>() {

            /**
             * Formats a room for display.
             */
            @Override
            public String toString(Room value) {

                if (value == null) {
                    return "";
                }

                return "Room " + value.roomNumber()
                        + " — " + resolveTypeName(
                        value.roomTypeId());
            }

            /**
             * Converts editable text into a room.
             */
            @Override
            public Room fromString(String text) {
                return null;
            }
        });

        room.valueProperty().addListener(
                (observable, oldValue, newValue) -> {

                    if (newValue != null) {

                        roomTypes.stream()

                                .filter(type ->
                                        type.roomTypeId()
                                                == newValue.roomTypeId())

                                .findFirst()

                                .ifPresent(type ->
                                        nightlyRate.setText(
                                                type.basePrice()
                                                        .toPlainString()));
                    }
                });
    }

    /**
     * Resolves the name of a room type.
     *
     * @param roomTypeId the room type identifier
     * @return the room type name
     */
    private String resolveTypeName(int roomTypeId) {

        return roomTypes.stream()

                .filter(type ->
                        type.roomTypeId() == roomTypeId)

                .map(RoomType::typeName)

                .findFirst()

                .orElse("#" + roomTypeId);
    }

    /**
     * Builds the room assignment interface.
     */
    private void build() {

        setSpacing(16);

        getStyleClass().add("entity-form");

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

        nightlyRate.setPromptText("e.g. 450.00");

        EntityPageSupport.addField(
                form, 0, "Room *", room);

        EntityPageSupport.addField(
                form, 1, "Nightly rate *", nightlyRate);

        Label hint = new Label(
                "The room type base price is suggested automatically. "
                        + "You may specify a different nightly rate.");

        hint.setWrapText(true);

        hint.getStyleClass().add("form-hint");

        getChildren().addAll(form, hint);
    }

    /**
     * Validates and collects the room assignment.
     *
     * @return the validated reservation room record
     */
    public ReservationRoom collect() {

        ValidationUtils.requireNonNull(
                room.getValue(), "Room");

        BigDecimal rate;

        try {

            rate = new BigDecimal(
                    nightlyRate.getText().trim());

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Nightly rate must be a valid monetary amount.");
        }

        ValidationUtils.requireMoney(
                rate, "Nightly rate");

        return new ReservationRoom(

                reservationId,

                room.getValue().roomId(),

                rate
        );
    }
}