package com.hotel.gui.dialog;

import com.hotel.gui.GuiContext;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.Employee;
import com.hotel.model.Hotel;
import com.hotel.util.ValidationUtils;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

/**
 * Provides the employee creation and editing form.
 */
public final class EmployeeForm extends VBox {

    private final Employee existing;

    private final ComboBox<Hotel> hotel =
            new ComboBox<>();

    private final TextField firstName =
            EntityPageSupport.field("");

    private final TextField lastName =
            EntityPageSupport.field("");

    private final TextField jobTitle =
            EntityPageSupport.field("");

    private final TextField phoneNumber =
            EntityPageSupport.field("");

    private final TextField idNumber =
            EntityPageSupport.field("");

    private final TextField email =
            EntityPageSupport.field("");

    /**
     * Constructs an employee form.
     *
     * @param context the graphical application context
     * @param existing the existing employee, or null
     */
    public EmployeeForm(
            GuiContext context,
            Employee existing) {

        this.existing = existing;

        configureHotelSelector(context);

        populateExisting();

        build();
    }

    /**
     * Configures the hotel selection control.
     *
     * @param context the graphical application context
     */
    private void configureHotelSelector(
            GuiContext context) {

        hotel.getItems().setAll(
                context.getApplicationData().getHotels());

        hotel.setPromptText("Select a hotel");

        hotel.setMaxWidth(Double.MAX_VALUE);

        hotel.setConverter(new StringConverter<>() {

            /**
             * Formats a hotel for display.
             */
            @Override
            public String toString(Hotel value) {

                if (value == null) {
                    return "";
                }

                return value.name()
                        + " — "
                        + value.city();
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
     * Populates the existing employee information.
     */
    private void populateExisting() {

        if (existing == null) {
            return;
        }

        hotel.getItems().stream()

                .filter(value ->
                        value.hotelId() == existing.hotelId())

                .findFirst()

                .ifPresent(hotel::setValue);

        firstName.setText(existing.firstName());

        lastName.setText(existing.lastName());

        jobTitle.setText(existing.jobTitle());

        phoneNumber.setText(existing.phoneNumber());

        idNumber.setText(existing.idNumber());

        email.setText(

                existing.email() == null

                        ? ""

                        : existing.email()
        );
    }

    /**
     * Builds the employee form interface.
     */
    private void build() {

        setSpacing(18);

        getStyleClass().add("entity-form");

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

        firstName.setPromptText("First name");

        lastName.setPromptText("Last name");

        jobTitle.setPromptText("e.g. Hotel Manager");

        phoneNumber.setPromptText("e.g. +966501234567");

        idNumber.setPromptText("Identity number");

        email.setPromptText("name@example.com");

        EntityPageSupport.addField(
                form, 0, "Hotel *", hotel);

        EntityPageSupport.addField(
                form, 1, "First name *", firstName);

        EntityPageSupport.addField(
                form, 2, "Last name *", lastName);

        EntityPageSupport.addField(
                form, 3, "Job title *", jobTitle);

        EntityPageSupport.addField(
                form, 4, "Phone number *", phoneNumber);

        EntityPageSupport.addField(
                form, 5, "Identity number *", idNumber);

        EntityPageSupport.addField(
                form, 6, "Email", email);

        Label hint = new Label(

                "Each employee belongs to one hotel. "
                        + "Identity numbers and provided email "
                        + "addresses must be unique."
        );

        hint.setWrapText(true);

        hint.getStyleClass().add("form-hint");

        getChildren().addAll(form, hint);
    }

    /**
     * Validates and collects the employee information.
     *
     * @return the validated employee record
     */
    public Employee collect() {

        ValidationUtils.requireNonNull(
                hotel.getValue(), "Hotel");

        String first = firstName.getText().trim();

        String last = lastName.getText().trim();

        String job = jobTitle.getText().trim();

        String phone = phoneNumber.getText().trim();

        String identity = idNumber.getText().trim();

        String emailAddress =
                ValidationUtils.normalizeOptionalText(
                        email.getText());

        ValidationUtils.requireText(
                first, "First name", 50);

        ValidationUtils.requireText(
                last, "Last name", 50);

        ValidationUtils.requireText(
                job, "Job title", 50);

        ValidationUtils.requirePhoneNumber(phone);

        ValidationUtils.requireText(
                identity, "Identity number", 30);

        ValidationUtils.validateEmail(emailAddress);

        return new Employee(

                existing == null
                        ? 0 : existing.employeeId(),

                hotel.getValue().hotelId(),

                first,

                last,

                job,

                phone,

                identity,

                emailAddress
        );
    }
}