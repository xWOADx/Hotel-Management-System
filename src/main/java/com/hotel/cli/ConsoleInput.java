package com.hotel.cli;

import com.hotel.exception.ValidationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Provides reusable methods for reading and converting
 * console input.
 */
public final class ConsoleInput {

    private final Scanner scanner;

    /**
     * Constructs a console input handler.
     *
     * @param scanner the shared console scanner
     */
    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Reads a line of text from the console.
     *
     * @param prompt the input prompt
     * @return the entered text without surrounding whitespace
     */
    public String readString(String prompt) {

        System.out.print(prompt + ": ");

        return scanner.nextLine().strip();
    }

    /**
     * Reads an integer value.
     *
     * @param prompt the input prompt
     * @return the entered integer
     * @throws ValidationException if the input is invalid
     */
    public int readInt(String prompt) {

        String value = readString(prompt);

        try {

            return Integer.parseInt(value);

        } catch (NumberFormatException e) {

            throw new ValidationException(
                    prompt + " must be a valid integer.");
        }
    }

    /**
     * Reads an optional integer value.
     *
     * @param prompt the input prompt
     * @return the entered integer, or null if blank
     * @throws ValidationException if the input is invalid
     */
    public Integer readOptionalInt(String prompt) {

        String value = readString(
                prompt + " (Enter to skip)");

        if (value.isEmpty()) {
            return null;
        }

        try {

            return Integer.valueOf(value);

        } catch (NumberFormatException e) {

            throw new ValidationException(
                    prompt + " must be a valid integer.");
        }
    }

    /**
     * Reads a decimal value.
     *
     * @param prompt the input prompt
     * @return the entered decimal value
     * @throws ValidationException if the input is invalid
     */
    public BigDecimal readDecimal(String prompt) {

        String value = readString(prompt);

        try {

            return new BigDecimal(value);

        } catch (NumberFormatException e) {

            throw new ValidationException(
                    prompt + " must be a valid decimal number.");
        }
    }

    /**
     * Reads a date in ISO format.
     *
     * @param prompt the input prompt
     * @return the entered date
     * @throws ValidationException if the date is invalid
     */
    public LocalDate readDate(String prompt) {

        String value = readString(
                prompt + " (YYYY-MM-DD)");

        return parseDate(value);
    }

    /**
     * Reads an optional date in ISO format.
     *
     * @param prompt the input prompt
     * @return the entered date, or null if blank
     * @throws ValidationException if the date is invalid
     */
    public LocalDate readOptionalDate(String prompt) {

        String value = readString(
                prompt + " (YYYY-MM-DD, Enter to skip)");

        if (value.isEmpty()) {
            return null;
        }

        return parseDate(value);
    }

    /**
     * Displays enum constants and reads a required selection.
     *
     * @param prompt the selection prompt
     * @param enumType the enum class
     * @param <E> the enum type
     * @return the selected enum constant
     * @throws ValidationException if the selection is invalid
     */
    public <E extends Enum<E>> E readEnum(
            String prompt, Class<E> enumType) {

        E[] values = enumType.getEnumConstants();

        printEnumOptions(values);

        int choice = readInt(prompt);

        if (choice < 1 || choice > values.length) {

            throw new ValidationException(
                    "Invalid selection.");
        }

        return values[choice - 1];
    }

    /**
     * Displays enum constants and reads an optional selection.
     *
     * @param prompt the selection prompt
     * @param enumType the enum class
     * @param <E> the enum type
     * @return the selected enum constant, or null if skipped
     * @throws ValidationException if the selection is invalid
     */
    public <E extends Enum<E>> E readOptionalEnum(
            String prompt, Class<E> enumType) {

        E[] values = enumType.getEnumConstants();

        printEnumOptions(values);

        Integer choice = readOptionalInt(prompt);

        if (choice == null) {
            return null;
        }

        if (choice < 1 || choice > values.length) {

            throw new ValidationException(
                    "Invalid selection.");
        }

        return values[choice - 1];
    }

    /**
     * Reads a yes or no confirmation.
     *
     * @param prompt the confirmation prompt
     * @return true for yes, false for no
     * @throws ValidationException if the response is invalid
     */
    public boolean confirm(String prompt) {

        String value = readString(prompt + " (y/n)");

        if (value.equalsIgnoreCase("y")) {
            return true;
        }

        if (value.equalsIgnoreCase("n")) {
            return false;
        }

        throw new ValidationException(
                "Please enter y or n.");
    }

    /**
     * Converts text into a LocalDate.
     *
     * @param value the date text
     * @return the parsed date
     * @throws ValidationException if the date is invalid
     */
    private LocalDate parseDate(String value) {

        try {

            return LocalDate.parse(value);

        } catch (DateTimeParseException e) {

            throw new ValidationException(
                    "Invalid date. Use YYYY-MM-DD.");
        }
    }

    /**
     * Displays numbered enum constants.
     *
     * @param values the available enum constants
     * @param <E> the enum type
     */
    private <E extends Enum<E>> void printEnumOptions(
            E[] values) {

        for (int i = 0; i < values.length; i++) {

            System.out.printf(
                    "%d. %s%n",
                    i + 1,
                    values[i].name());
        }
    }
}