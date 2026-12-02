package com.hotel.util;

import com.hotel.exception.ValidationException;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Provides reusable validation and normalization methods
 * for the service layer.
 */
public final class ValidationUtils {

    /**
     * Prevents instantiation of this utility class.
     */
    private ValidationUtils() {}

    /**
     * Validates that an object is not null.
     *
     * @param value the object to validate
     * @param fieldName the name of the field
     * @throws ValidationException if the value is null
     */
    public static void requireNonNull(Object value, String fieldName) {
        if (value == null) {
            throw new ValidationException(fieldName + " is required.");
        }
    }

    /**
     * Validates a required text field and its maximum length.
     *
     * @param value the text to validate
     * @param fieldName the name of the field
     * @param maxLength the maximum permitted length
     * @throws ValidationException if the text is invalid
     */
    public static void requireText(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " is required.");
        }
        validateLength(value, fieldName, maxLength);
    }

    /**
     * Validates the maximum length of an optional text field.
     *
     * @param value the text to validate
     * @param fieldName the name of the field
     * @param maxLength the maximum permitted length
     * @throws ValidationException if the maximum length is exceeded
     */
    public static void validateLength(String value, String fieldName, int maxLength) {
        if (value != null && value.codePointCount(0, value.length()) > maxLength) {
            throw new ValidationException(fieldName + " must not exceed " + maxLength + " characters.");
        }
    }

    /**
     * Validates that an identifier is positive.
     *
     * @param id the identifier to validate
     * @param fieldName the name of the identifier
     * @throws ValidationException if the identifier is invalid
     */
    public static void requirePositiveId(int id, String fieldName) {
        if (id <= 0) {
            throw new ValidationException(
                    fieldName + " must be positive.");
        }
    }

    /**
     * Validates that an integer is within an inclusive range.
     *
     * @param value the integer to validate
     * @param fieldName the name of the field
     * @param min the minimum permitted value
     * @param max the maximum permitted value
     * @throws ValidationException if the value is outside the range
     */
    public static void requireRange(int value, String fieldName, int min, int max) {
        if (value < min || value > max) {
            throw new ValidationException(fieldName + " must be between " + min + " and " + max + ".");
        }
    }

    /**
     * Validates a positive monetary value compatible
     * with the database type DECIMAL(10,2).
     *
     * @param value the monetary value
     * @param fieldName the name of the field
     * @throws ValidationException if the monetary value is invalid
     */
    public static void requireMoney(BigDecimal value,
                                    String fieldName) {

        requireNonNull(value, fieldName);

        if (value.signum() <= 0) {
            throw new ValidationException(
                    fieldName + " must be greater than zero.");
        }

        if (value.stripTrailingZeros().scale() > 2) {
            throw new ValidationException(
                    fieldName + " must not exceed two decimal places.");
        }

        if (value.compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new ValidationException(
                    fieldName + " exceeds the maximum permitted amount.");
        }
    }

    /**
     * Validates a required phone number.
     * Supports local and international phone number formats.
     *
     * @param phoneNumber the phone number to validate
     * @throws ValidationException if the phone number is invalid
     */
    public static void requirePhoneNumber(String phoneNumber) {

        requireText(phoneNumber, "Phone number", 20);

        if (!phoneNumber.matches("\\+?[0-9][0-9 ()-]*")) {
            throw new ValidationException(
                    "Invalid phone number format.");
        }

        String digits = phoneNumber.replaceAll("[^0-9]", "");

        if (digits.length() < 7 || digits.length() > 15) {
            throw new ValidationException(
                    "Phone number must contain between 7 and 15 digits.");
        }
    }

    /**
     * Validates an optional email address.
     *
     * @param email the email address to validate
     * @throws ValidationException if the email address is invalid
     */
    public static void validateEmail(String email) {

        if (email == null || email.isBlank()) {
            return;
        }

        validateLength(email, "Email", 100);

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new ValidationException(
                    "Invalid email address format.");
        }
    }

    /**
     * Validates a reservation date range.
     *
     * @param checkInDate the check-in date
     * @param checkOutDate the check-out date
     * @throws ValidationException if the date range is invalid
     */
    public static void requireDateRange(LocalDate checkInDate,
                                        LocalDate checkOutDate) {

        requireNonNull(checkInDate, "Check-in date");
        requireNonNull(checkOutDate, "Check-out date");

        if (!checkOutDate.isAfter(checkInDate)) {
            throw new ValidationException(
                    "Check-out date must be after check-in date.");
        }
    }

    /**
     * Removes surrounding whitespace and converts
     * blank optional text to null.
     *
     * @param value the text to normalize
     * @return the normalized text, or null if blank
     */
    public static String normalizeOptionalText(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.strip();
    }

    /**
     * Normalizes an optional search term.
     *
     * @param value the search term
     * @return the normalized search term, or an empty string
     */
    public static String normalizeSearchTerm(String value) {

        return value == null ? "" : value.strip();
    }
}