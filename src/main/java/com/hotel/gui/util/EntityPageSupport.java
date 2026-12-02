package com.hotel.gui.util;

import com.hotel.gui.GuiContext;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.concurrent.Callable;
import java.util.function.Function;
import com.hotel.gui.component.EmptyState;
import javafx.util.Duration;

/**
 * Provides reusable controls and operations for entity pages.
 */
public final class EntityPageSupport {

    private EntityPageSupport() {
    }

    /**
     * Creates a consistently styled application button.
     *
     * @param text the button text
     * @param style the CSS style class
     * @return the configured button
     */
    public static Button button(
            String text,
            String style) {

        Button button = new Button(text);

        button.getStyleClass().add(style);

        button.setAccessibleText(text);

        button.setMinHeight(36);

        return button;
    }

    /**
     * Installs an accessible tooltip on a control.
     *
     * @param control the target control
     * @param description the tooltip description
     */
    public static void installTooltip(
            Control control,
            String description) {

        Tooltip tooltip = new Tooltip(description);

        tooltip.setShowDelay(
                Duration.millis(400));

        tooltip.setShowDuration(
                Duration.seconds(8));

        tooltip.setWrapText(true);

        tooltip.setMaxWidth(280);

        control.setTooltip(tooltip);

        control.setAccessibleHelp(description);
    }

    /**
     * Creates a consistently styled entity records table.
     *
     * @param <T> the record type
     * @return the configured table
     */
    public static <T> TableView<T> table() {

        TableView<T> table = new TableView<>();

        table.getStyleClass().add("data-table");

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        table.setPlaceholder(

                new EmptyState(

                        "No records found",

                        "There are no records matching "
                                + "the current view."
                )
        );

        table.getSelectionModel().setSelectionMode(
                SelectionMode.SINGLE);

        return table;
    }

    /**
     * Creates a typed table column.
     *
     * @param title the column title
     * @param extractor the value extractor
     * @param <T> the record type
     * @param <V> the column value type
     * @return the configured column
     */
    public static <T, V> TableColumn<T, V> column(
            String title,
            Function<T, V> extractor) {

        TableColumn<T, V> column =
                new TableColumn<>(title);

        column.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<>(
                        extractor.apply(cell.getValue())));

        return column;
    }

    /**
     * Creates a styled text input.
     *
     * @param value the initial value
     * @return the text field
     */
    public static TextField field(String value) {

        TextField field = new TextField(
                value == null ? "" : value);

        field.getStyleClass().add("form-input");

        field.setMaxWidth(Double.MAX_VALUE);

        return field;
    }

    /**
     * Adds a labeled input to a form.
     *
     * @param form the form grid
     * @param row the row index
     * @param title the field label
     * @param input the input control
     */
    public static void addField(
            GridPane form,
            int row,
            String title,
            Control input) {

        Label label = new Label(title);

        label.getStyleClass().add("form-label");

        label.setLabelFor(input);

        form.add(label, 0, row);

        form.add(input, 1, row);
    }

    /**
     * Executes a database modification asynchronously
     * and refreshes application records afterward.
     *
     * @param context the graphical application context
     * @param operation the database modification
     * @param successMessage the success notification
     * @param <T> the operation result type
     */
    public static <T> void mutate(

            GuiContext context,

            java.util.concurrent.Callable<T> operation,

            String successMessage) {

        if (context.getTaskManager().isBusy()

                || context.getDataManager().isLoading()) {

            context.getNotificationManager().warning(

                    "Another operation is in progress. "
                            + "Please retry when it finishes.");

            return;
        }

        context.getTaskManager().execute(

                () -> {

                    T result = operation.call();

                    if (Boolean.FALSE.equals(result)) {

                        throw new IllegalStateException(

                                "The requested record "
                                        + "was not modified.");
                    }

                    return result;
                },

                result -> {

                    context.getNotificationManager()
                            .success(successMessage);

                    context.getDataManager().refresh(

                            () -> {
                            },

                            error -> context
                                    .getNotificationManager()
                                    .warning(

                                            "Changes were saved, "
                                                    + "but refreshing "
                                                    + "the records failed.")
                    );
                },

                error -> {

                    String message = error.getMessage();

                    context.getNotificationManager().error(

                            message == null || message.isBlank()

                                    ? "The operation failed."

                                    : message
                    );

                    context.getDataManager().refresh(

                            () -> {
                            },

                            refreshError -> context
                                    .getNotificationManager()
                                    .warning(

                                            "Unable to synchronize "
                                                    + "database records.")
                    );
                }
        );
    }
}