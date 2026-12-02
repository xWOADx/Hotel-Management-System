package com.hotel.gui.dialog;

import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.Hotel;
import com.hotel.model.RoomType;
import com.hotel.util.ValidationUtils;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.util.List;

/**
 * Provides the room type creation and editing form.
 */
public final class RoomTypeForm extends VBox {

    private final RoomType existingRoomType;

    private final ComboBox<Hotel> hotel =
            new ComboBox<>();

    private final TextField typeName;

    private final TextField maxOccupancy;

    private final TextField basePrice;

    private final TextArea description =
            new TextArea();

    /**
     * Constructs a room type form.
     *
     * @param existingRoomType the existing room type,
     *                         or null for creation
     * @param hotels the available hotels
     */
    public RoomTypeForm(
            RoomType existingRoomType,
            List<Hotel> hotels) {

        this.existingRoomType = existingRoomType;

        typeName = EntityPageSupport.field(
                existingRoomType == null
                        ? "" : existingRoomType.typeName());

        maxOccupancy = EntityPageSupport.field(
                existingRoomType == null
                        ? ""
                        : String.valueOf(
                        existingRoomType.maxOccupancy()));

        basePrice = EntityPageSupport.field(
                existingRoomType == null
                        ? ""
                        : existingRoomType.basePrice()
                        .toPlainString());

        configureHotelSelector(hotels);

        description.setText(
                existingRoomType == null
                        || existingRoomType.description() == null
                        ? ""
                        : existingRoomType.description());

        build();
    }

    /**
     * Configures the hotel selection control.
     *
     * @param hotels the available hotels
     */
    private void configureHotelSelector(
            List<Hotel> hotels) {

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

        if (existingRoomType != null) {

            hotels.stream()

                    .filter(value ->
                            value.hotelId()
                                    == existingRoomType.hotelId())

                    .findFirst()

                    .ifPresent(hotel::setValue);
        }
    }

    /**
     * Builds the room type form.
     */
    private void build() {

        getStyleClass().add("entity-form");

        setSpacing(16);

        GridPane form = new GridPane();

        form.setHgap(18);

        form.setVgap(14);

        ColumnConstraints labels =
                new ColumnConstraints();

        labels.setMinWidth(130);

        ColumnConstraints inputs =
                new ColumnConstraints();

        inputs.setHgrow(Priority.ALWAYS);

        inputs.setFillWidth(true);

        form.getColumnConstraints().addAll(
                labels, inputs);

        typeName.setPromptText("e.g. Deluxe Suite");

        maxOccupancy.setPromptText("1–255");

        basePrice.setPromptText("e.g. 450.00");

        description.setPromptText(
                "Optional room type description");

        description.setWrapText(true);

        description.setPrefRowCount(4);

        EntityPageSupport.addField(
                form, 0, "Hotel *", hotel);

        EntityPageSupport.addField(
                form, 1, "Type name *", typeName);

        EntityPageSupport.addField(
                form, 2, "Max occupancy *", maxOccupancy);

        EntityPageSupport.addField(
                form, 3, "Base price *", basePrice);

        EntityPageSupport.addField(
                form, 4, "Description", description);

        Label hint = new Label(
                "Base price represents the standard nightly rate.");

        hint.getStyleClass().add("form-hint");

        hint.setWrapText(true);

        Label required = new Label("* Required fields");

        required.getStyleClass().add("form-hint");

        getChildren().addAll(
                form, hint, required);
    }

    /**
     * Validates and collects the submitted room type.
     *
     * @return the validated room type record
     */
    public RoomType collect() {

        Hotel selectedHotel = hotel.getValue();

        ValidationUtils.requireNonNull(
                selectedHotel, "Hotel");

        String name = typeName.getText().trim();

        ValidationUtils.requireText(
                name, "Room type name", 100);

        int occupancy = parseOccupancy();

        BigDecimal price = parsePrice();

        String details =
                ValidationUtils.normalizeOptionalText(
                        description.getText().trim());

        ValidationUtils.validateLength(
                details, "Description", 255);

        return new RoomType(

                existingRoomType == null
                        ? 0
                        : existingRoomType.roomTypeId(),

                selectedHotel.hotelId(),

                name,

                details,

                occupancy,

                price
        );
    }

    /**
     * Parses and validates the maximum occupancy.
     *
     * @return the maximum occupancy
     */
    private int parseOccupancy() {

        int value;

        try {

            value = Integer.parseInt(
                    maxOccupancy.getText().trim());

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Maximum occupancy must be an integer.");
        }

        ValidationUtils.requireRange(
                value, "Maximum occupancy", 1, 255);

        return value;
    }

    /**
     * Parses and validates the nightly base price.
     *
     * @return the validated base price
     */
    private BigDecimal parsePrice() {

        BigDecimal value;

        try {

            value = new BigDecimal(
                    basePrice.getText().trim());

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Base price must be a valid monetary amount.");
        }

        ValidationUtils.requireMoney(
                value, "Base price");

        return value;
    }
}