package com.hotel.cli;

import java.util.List;
import java.util.Optional;

/**
 * Provides reusable console output and formatting methods.
 */
public final class ConsoleOutput {

    private static final String SEPARATOR = "=".repeat(60);

    /**
     * Prevents instantiation of this utility class.
     */
    private ConsoleOutput() {
    }

    /**
     * Displays a formatted section heading.
     *
     * @param title the section title
     */
    public static void header(String title) {

        System.out.println();
        separator();
        System.out.println(title);
        separator();
    }

    /**
     * Displays a horizontal separator.
     */
    public static void separator() {

        System.out.println(SEPARATOR);
    }

    /**
     * Displays a success message.
     *
     * @param message the success message
     */
    public static void success(String message) {

        System.out.println("[SUCCESS] " + message);
    }

    /**
     * Displays an error message.
     *
     * @param message the error message
     */
    public static void error(String message) {

        System.out.println("[ERROR] " + message);
    }

    /**
     * Displays an informational message.
     *
     * @param message the informational message
     */
    public static void info(String message) {

        System.out.println("[INFO] " + message);
    }

    /**
     * Displays a single record.
     *
     * @param record the record to display
     */
    public static void printRecord(Object record) {

        System.out.println(record);
    }

    /**
     * Displays all records in a list.
     *
     * @param records the records to display
     * @param <T> the record type
     */
    public static <T> void printList(List<T> records) {

        if (records.isEmpty()) {

            info("No records found.");
            return;
        }

        for (T record : records) {

            printRecord(record);
            System.out.println("-".repeat(60));
        }

        System.out.println(
                "Total records: " + records.size());
    }

    /**
     * Displays an optional record if present.
     *
     * @param record the optional record
     * @param <T> the record type
     */
    public static <T> void printOptional(
            Optional<T> record) {

        if (record.isPresent()) {

            printRecord(record.get());

        } else {

            info("Record not found.");
        }
    }

    /**
     * Displays the result of a database modification.
     *
     * @param result whether the operation affected a record
     * @param successMessage the message displayed on success
     */
    public static void printResult(
            boolean result, String successMessage) {

        if (result) {

            success(successMessage);

        } else {

            info("No record was affected.");
        }
    }
}