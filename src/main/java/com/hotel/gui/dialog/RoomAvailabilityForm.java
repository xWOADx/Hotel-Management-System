package com.hotel.gui.dialog;

import com.hotel.gui.state.RoomAvailabilityCriteria;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.Hotel;
import com.hotel.util.ValidationUtils;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;

/**
 * Provides the date-based room availability search form.
 */
public final class RoomAvailabilityForm extends VBox {

    private final ComboBox<Hotel> hotel =
            new ComboBox<>();

    private final DatePicker checkIn =
            new DatePicker(LocalDate.now());

    private final DatePicker checkOut =
            new DatePicker(LocalDate.now().plusDays(1));

    /**
     * Constructs a room availability form.
     *
     * @param hotels the available hotels
     * @param selectedHotel the initially selected hotel
     */
    public RoomAvailabilityForm(
            List<Hotel> hotels,
            Hotel selectedHotel) {

        hotel.getItems().setAll(hotels);

        hotel.setValue(selectedHotel);

        configureHotelSelector();

        build();
    }

    /**
     * Configures the hotel selector.
     */
    private void configureHotelSelector() {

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
                        : value.name();
            }

            /**
             * Converts editable text into a hotel.
             */
            @Override
            public Hotel fromString(String text) {

                return null;
            }
        });
    }

    /**
     * Builds the availability search form.
     */
    private void build() {

        setSpacing(16);

        getStyleClass().add("entity-form");

        GridPane form = new GridPane();

        form.setHgap(18);

        form.setVgap(14);

        ColumnConstraints labels =
                new ColumnConstraints();

        labels.setMinWidth(110);

        ColumnConstraints inputs =
                new ColumnConstraints();

        inputs.setHgrow(Priority.ALWAYS);

        form.getColumnConstraints().addAll(
                labels, inputs);

        checkIn.setMaxWidth(Double.MAX_VALUE);

        checkOut.setMaxWidth(Double.MAX_VALUE);

        checkIn.setEditable(false);

        checkOut.setEditable(false);

        checkIn.valueProperty().addListener(

                (observable, oldDate, newDate) -> {

                    if (newDate != null

                            && (checkOut.getValue() == null

                            || !checkOut.getValue()
                            .isAfter(newDate))) {

                        checkOut.setValue(
                                newDate.plusDays(1));
                    }
                });

        EntityPageSupport.addField(
                form, 0, "Hotel *", hotel);

        EntityPageSupport.addField(
                form, 1, "Check-in *", checkIn);

        EntityPageSupport.addField(
                form, 2, "Check-out *", checkOut);

        Label hint = new Label(

                "Only operational rooms without overlapping "
                        + "active reservations will be displayed.");

        hint.setWrapText(true);

        hint.getStyleClass().add("form-hint");

        getChildren().addAll(form, hint);
    }

    /**
     * Validates and collects the availability criteria.
     *
     * @return the validated search criteria
     */
    public RoomAvailabilityCriteria collect() {

        ValidationUtils.requireNonNull(
                hotel.getValue(), "Hotel");

        ValidationUtils.requireDateRange(
                checkIn.getValue(),
                checkOut.getValue());

        return new RoomAvailabilityCriteria(

                hotel.getValue().hotelId(),

                checkIn.getValue(),

                checkOut.getValue()
        );
    }
}