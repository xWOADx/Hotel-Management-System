package com.hotel.gui.dialog;

import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Provides validation support for nested JavaFX dialogs.
 */
public final class NodeValidation {

    /**
     * Prevents utility class instantiation.
     */
    private NodeValidation() {
    }

    /**
     * Installs validation on a dialog's confirmation button.
     *
     * @param dialog the dialog
     * @param collector the validated result supplier
     * @param <T> the result type
     */
    public static <T> void install(
            Dialog<T> dialog,
            Supplier<T> collector) {

        DialogPane pane = dialog.getDialogPane();

        Node content = pane.getContent();

        Label error = new Label();

        error.getStyleClass().add("form-error");

        error.setWrapText(true);

        error.setVisible(false);

        error.setManaged(false);

        pane.setContent(new VBox(12, content, error));

        AtomicReference<T> result =
                new AtomicReference<>();

        Node button = pane.lookupButton(ButtonType.OK);

        button.addEventFilter(
                ActionEvent.ACTION,
                event -> {

                    try {

                        result.set(collector.get());

                    } catch (RuntimeException e) {

                        result.set(null);

                        error.setText(e.getMessage());

                        error.setVisible(true);

                        error.setManaged(true);

                        event.consume();
                    }
                });

        dialog.setResultConverter(

                type -> type == ButtonType.OK

                        ? result.get()

                        : null
        );
    }
}