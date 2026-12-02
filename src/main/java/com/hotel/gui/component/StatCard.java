package com.hotel.gui.component;

import com.hotel.gui.util.IconFactory;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import org.kordamp.ikonli.Ikon;

/**
 * Displays a dashboard key performance indicator.
 */
public final class StatCard extends VBox {

    private final Label valueLabel = new Label("—");

    private final Label descriptionLabel = new Label();

    /**
     * Constructs a dashboard statistics card.
     *
     * @param title the metric title
     * @param description the metric description
     * @param icon the metric icon
     */
    public StatCard(
            String title,
            String description,
            Ikon icon) {

        getStyleClass().add("stat-card");

        setMaxWidth(Double.MAX_VALUE);

        setMinHeight(145);

        Label titleLabel = new Label(title);

        titleLabel.getStyleClass().add("stat-label");

        StackPane iconContainer = new StackPane(
                IconFactory.create(icon, 22, "primary-icon"));

        iconContainer.getStyleClass().add(
                "stat-icon-container");

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(
                8, titleLabel, spacer, iconContainer);

        header.setAlignment(Pos.CENTER_LEFT);

        valueLabel.getStyleClass().add("stat-value");

        descriptionLabel.getStyleClass().add("muted-text");

        descriptionLabel.setText(description);

        descriptionLabel.setWrapText(true);

        getChildren().addAll(
                header,
                valueLabel,
                descriptionLabel);
    }

    /**
     * Updates the displayed metric value.
     *
     * @param value the formatted metric value
     */
    public void setValue(String value) {

        valueLabel.setText(value);
    }

    /**
     * Updates the metric description.
     *
     * @param description the metric description
     */
    public void setDescription(String description) {

        descriptionLabel.setText(description);
    }
}