package com.hotel.gui.manager;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import com.hotel.gui.util.IconFactory;

import org.kordamp.ikonli.materialdesign2.MaterialDesignC;
import org.kordamp.ikonli.materialdesign2.MaterialDesignA;
import org.kordamp.ikonli.materialdesign2.MaterialDesignI;

/**
 * Manages animated application toast notifications.
 */
public final class NotificationManager {

    private static final int MAX_NOTIFICATIONS = 4;

    private final VBox container;
    private final AnimationManager animationManager;
    private final SoundManager soundManager;

    /**
     * Constructs the notification manager.
     *
     * @param animationManager the animation manager
     * @param soundManager the sound manager
     */
    public NotificationManager(
            AnimationManager animationManager,
            SoundManager soundManager) {

        this.animationManager = animationManager;
        this.soundManager = soundManager;

        container = new VBox(10);
        container.setAlignment(Pos.TOP_RIGHT);
        container.setPickOnBounds(false);
        container.setMaxWidth(390);
        container.setMaxHeight(Double.NEGATIVE_INFINITY);

        container.getStyleClass().add("notification-container");
    }

    /**
     * Returns the notification overlay container.
     *
     * @return the notification container
     */
    public VBox getContainer() {

        return container;
    }

    /**
     * Displays a success notification.
     *
     * @param message the notification message
     */
    public void success(String message) {

        show(NotificationType.SUCCESS, "Success", message);
    }

    /**
     * Displays an error notification.
     *
     * @param message the notification message
     */
    public void error(String message) {

        show(NotificationType.ERROR, "Error", message);
    }

    /**
     * Displays a warning notification.
     *
     * @param message the notification message
     */
    public void warning(String message) {

        show(NotificationType.WARNING, "Warning", message);
    }

    /**
     * Displays an information notification.
     *
     * @param message the notification message
     */
    public void information(String message) {

        show(NotificationType.INFORMATION, "Information", message);
    }

    /**
     * Displays a notification on the JavaFX Application Thread.
     *
     * @param type the notification type
     * @param title the notification title
     * @param message the notification message
     */
    public void show(
            NotificationType type,
            String title,
            String message) {

        if (!Platform.isFxApplicationThread()) {

            Platform.runLater(
                    () -> show(type, title, message));

            return;
        }

        while (container.getChildren().size()
                >= MAX_NOTIFICATIONS) {

            var oldest = container.getChildren().getFirst();

            animationManager.stop(oldest);
            container.getChildren().remove(oldest);
        }

        HBox notification = createNotification(
                type, title, message);

        container.getChildren().add(notification);

        animationManager.notificationEnter(notification);

        playSound(type);

        PauseTransition timeout = new PauseTransition(
                Duration.seconds(
                        type == NotificationType.ERROR ? 7 : 4));

        timeout.setOnFinished(
                event -> dismiss(notification));

        notification.setOnMouseEntered(
                event -> timeout.pause());

        notification.setOnMouseExited(
                event -> timeout.play());

        timeout.play();
    }

    /**
     * Creates the notification interface.
     *
     * @param type the notification type
     * @param title the notification title
     * @param message the notification message
     * @return the notification node
     */
    private HBox createNotification(
            NotificationType type,
            String title,
            String message) {

        var icon = switch (type) {

            case SUCCESS -> IconFactory.create(
                    MaterialDesignC.CHECK_CIRCLE, 24);

            case ERROR -> IconFactory.create(
                    MaterialDesignC.CLOSE_CIRCLE, 24);

            case WARNING -> IconFactory.create(
                    MaterialDesignA.ALERT_CIRCLE, 24);

            case INFORMATION -> IconFactory.create(
                    MaterialDesignI.INFORMATION, 24);
        };

        icon.getStyleClass().add("notification-icon");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("notification-title");

        Label messageLabel = new Label(message);
        messageLabel.setWrapText(true);
        messageLabel.getStyleClass().add("notification-message");

        VBox content = new VBox(
                4, titleLabel, messageLabel);

        HBox.setHgrow(content, Priority.ALWAYS);

        Button closeButton = new Button();

        closeButton.setGraphic(
                IconFactory.create(MaterialDesignC.CLOSE, 16));

        closeButton.getStyleClass().add("icon-button");

        HBox notification = new HBox(
                12, icon, content, closeButton);

        notification.setAlignment(Pos.TOP_LEFT);

        notification.getStyleClass().addAll(
                "notification",
                "notification-" + type.name().toLowerCase(
                        java.util.Locale.ROOT)
        );

        closeButton.setOnAction(
                event -> dismiss(notification));

        return notification;
    }

    /**
     * Dismisses a notification.
     *
     * @param notification the notification to dismiss
     */
    private void dismiss(HBox notification) {

        if (!container.getChildren().contains(notification)
                || notification.isMouseTransparent()) {

            return;
        }

        notification.setMouseTransparent(true);

        animationManager.fadeOut(
                notification,
                () -> container.getChildren().remove(notification)
        );
    }

    /**
     * Plays the corresponding notification sound.
     *
     * @param type the notification type
     */
    private void playSound(NotificationType type) {

        switch (type) {

            case SUCCESS -> soundManager.success();

            case ERROR -> soundManager.error();

            case WARNING -> soundManager.warning();

            case INFORMATION -> soundManager.information();
        }
    }

    /**
     * Removes all displayed notifications.
     */
    public void clear() {

        container.getChildren().forEach(animationManager::stop);

        container.getChildren().clear();
    }
}