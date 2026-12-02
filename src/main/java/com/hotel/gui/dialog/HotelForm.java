package com.hotel.gui.dialog;

import com.hotel.gui.state.HotelFormData;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.Hotel;
import com.hotel.util.ValidationUtils;

import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Provides the hotel creation and editing form.
 */
public final class HotelForm extends VBox {

    private final Hotel existingHotel;

    private final TextField name;
    private final TextField country;
    private final TextField region;
    private final TextField city;
    private final TextField street;

    private final ComboBox<Integer> starRating =
            new ComboBox<>();

    private final TextArea phoneNumbers =
            new TextArea();

    /**
     * Constructs a hotel form.
     *
     * @param existingHotel the hotel being edited,
     *                      or null for creation
     */
    public HotelForm(Hotel existingHotel) {

        this.existingHotel = existingHotel;

        name = EntityPageSupport.field(
                existingHotel == null
                        ? "" : existingHotel.name());

        country = EntityPageSupport.field(
                existingHotel == null
                        ? "" : existingHotel.country());

        region = EntityPageSupport.field(
                existingHotel == null
                        ? "" : existingHotel.region());

        city = EntityPageSupport.field(
                existingHotel == null
                        ? "" : existingHotel.city());

        street = EntityPageSupport.field(
                existingHotel == null
                        ? "" : existingHotel.street());

        build();
    }

    /**
     * Builds the hotel form controls.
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

        inputs.setFillWidth(true);

        form.getColumnConstraints().addAll(
                labels, inputs);

        starRating.getItems().addAll(
                1, 2, 3, 4, 5);

        starRating.setPromptText("Not specified");

        starRating.setMaxWidth(Double.MAX_VALUE);

        if (existingHotel != null) {

            starRating.setValue(
                    existingHotel.starRating());
        }

        Button clearRating =
                EntityPageSupport.button(
                        "Clear rating", "ghost-button");

        clearRating.setOnAction(event -> {

            starRating.getSelectionModel()
                    .clearSelection();

            starRating.setValue(null);
        });

        EntityPageSupport.addField(
                form, 0, "Hotel name *", name);

        EntityPageSupport.addField(
                form, 1, "Country *", country);

        EntityPageSupport.addField(
                form, 2, "Region *", region);

        EntityPageSupport.addField(
                form, 3, "City *", city);

        EntityPageSupport.addField(
                form, 4, "Street *", street);

        EntityPageSupport.addField(
                form, 5, "Star rating", starRating);

        form.add(clearRating, 1, 6);

        getChildren().add(form);

        if (existingHotel == null) {

            Label label = new Label(
                    "Phone numbers *");

            label.getStyleClass().add("form-label");

            Label hint = new Label(
                    "Enter at least one phone number, "
                            + "one per line.");

            hint.getStyleClass().add("form-hint");

            phoneNumbers.setPrefRowCount(3);

            phoneNumbers.setPromptText(
                    "+966 11 123 4567");

            getChildren().addAll(
                    label, hint, phoneNumbers);
        }

        Label required = new Label(
                "* Required fields");

        required.getStyleClass().add("form-hint");

        getChildren().add(required);
    }

    /**
     * Validates and collects the submitted form data.
     *
     * @return the validated hotel form data
     */
    public HotelFormData collect() {

        String hotelName = name.getText().trim();

        String hotelCountry = country.getText().trim();

        String hotelRegion = region.getText().trim();

        String hotelCity = city.getText().trim();

        String hotelStreet = street.getText().trim();

        ValidationUtils.requireText(
                hotelName, "Hotel name", 255);

        ValidationUtils.requireText(
                hotelCountry, "Country", 60);

        ValidationUtils.requireText(
                hotelRegion, "Region", 60);

        ValidationUtils.requireText(
                hotelCity, "City", 60);

        ValidationUtils.requireText(
                hotelStreet, "Street", 60);

        Hotel hotel = new Hotel(

                existingHotel == null
                        ? 0 : existingHotel.hotelId(),

                hotelName,

                hotelCountry,

                hotelRegion,

                hotelCity,

                hotelStreet,

                starRating.getValue()
        );

        List<String> phones = new ArrayList<>();

        if (existingHotel == null) {

            phoneNumbers.getText().lines()

                    .map(String::trim)

                    .filter(value -> !value.isEmpty())

                    .forEach(phones::add);

            if (phones.isEmpty()) {

                throw new IllegalArgumentException(
                        "At least one phone number is required.");
            }

            if (new HashSet<>(phones).size()
                    != phones.size()) {

                throw new IllegalArgumentException(
                        "Duplicate phone numbers are not allowed.");
            }

            phones.forEach(
                    ValidationUtils::requirePhoneNumber);
        }

        return new HotelFormData(hotel, phones);
    }
}