package com.hotel.gui.dialog;

import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.Guest;
import com.hotel.util.ValidationUtils;

import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Provides the guest creation and editing form.
 */
public final class GuestForm extends VBox {

    private final Guest existingGuest;

    private final TextField firstName;

    private final TextField lastName;

    private final TextField email;

    private final TextField phoneNumber;

    private final TextField idNumber;

    /**
     * Constructs a guest form.
     *
     * @param existingGuest the existing guest,
     *                      or null for creation
     */
    public GuestForm(Guest existingGuest) {

        this.existingGuest = existingGuest;

        firstName = EntityPageSupport.field(
                existingGuest == null
                        ? "" : existingGuest.firstName());

        lastName = EntityPageSupport.field(
                existingGuest == null
                        ? "" : existingGuest.lastName());

        email = EntityPageSupport.field(
                existingGuest == null
                        ? "" : existingGuest.email());

        phoneNumber = EntityPageSupport.field(
                existingGuest == null
                        ? "" : existingGuest.phoneNumber());

        idNumber = EntityPageSupport.field(
                existingGuest == null
                        ? "" : existingGuest.idNumber());

        build();
    }

    /**
     * Builds the guest form interface.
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

        firstName.setPromptText("First name");

        lastName.setPromptText("Last name");

        email.setPromptText("guest@example.com");

        phoneNumber.setPromptText("+966 50 123 4567");

        idNumber.setPromptText("Identity or passport number");

        EntityPageSupport.addField(
                form, 0, "First name *", firstName);

        EntityPageSupport.addField(
                form, 1, "Last name *", lastName);

        EntityPageSupport.addField(
                form, 2, "Identity number *", idNumber);

        EntityPageSupport.addField(
                form, 3, "Phone number *", phoneNumber);

        EntityPageSupport.addField(
                form, 4, "Email address", email);

        Label hint = new Label(

                "Identity numbers must be unique. "
                        + "Email addresses must also be unique "
                        + "when provided.");

        hint.setWrapText(true);

        hint.getStyleClass().add("form-hint");

        Label required = new Label("* Required fields");

        required.getStyleClass().add("form-hint");

        getChildren().addAll(form, hint, required);
    }

    /**
     * Validates and collects the submitted guest information.
     *
     * @return the validated guest record
     */
    public Guest collect() {

        String first = firstName.getText().trim();

        String last = lastName.getText().trim();

        String identity = idNumber.getText().trim();

        String phone = phoneNumber.getText().trim();

        String emailAddress =
                ValidationUtils.normalizeOptionalText(
                        email.getText().trim());

        ValidationUtils.requireText(
                first, "First name", 50);

        ValidationUtils.requireText(
                last, "Last name", 50);

        ValidationUtils.requireText(
                identity, "Identity number", 30);

        ValidationUtils.requirePhoneNumber(phone);

        ValidationUtils.validateEmail(emailAddress);

        return new Guest(

                existingGuest == null
                        ? 0 : existingGuest.guestId(),

                first,

                last,

                emailAddress,

                phone,

                identity
        );
    }
}