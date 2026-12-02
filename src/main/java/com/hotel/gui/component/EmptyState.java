package com.hotel.gui.component;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Displays a consistent empty-content state.
 */
public final class EmptyState extends VBox {

    /**
     * Constructs an empty-content component.
     *
     * @param title the empty-state heading
     * @param description the explanatory message
     */
    public EmptyState(
            String title,
            String description) {

        setAlignment(Pos.CENTER);

        setSpacing(12);

        getStyleClass().add("app-empty-state");

        Label symbol = new Label("\u2014");

        symbol.getStyleClass().add(
                "empty-state-symbol");

        StackPane icon = new StackPane(symbol);

        icon.getStyleClass().add(
                "empty-state-icon");

        icon.setMinSize(58, 58);
        icon.setPrefSize(58, 58);
        icon.setMaxSize(58, 58);

        Label heading = new Label(title);

        heading.getStyleClass().add(
                "empty-state-heading");

        Label message = new Label(description);

        message.setWrapText(true);

        message.setMaxWidth(280);

        message.setTextAlignment(
                javafx.scene.text.TextAlignment.CENTER);

        message.getStyleClass().add(
                "empty-state-description");

        getChildren().addAll(

                icon,

                heading,

                message
        );

        setAccessibleText(
                title + ". " + description);
    }
}