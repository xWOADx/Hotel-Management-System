package com.hotel.gui.manager;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

import com.hotel.gui.util.IconFactory;

import org.kordamp.ikonli.materialdesign2.MaterialDesignA;
import org.kordamp.ikonli.materialdesign2.MaterialDesignC;
import org.kordamp.ikonli.materialdesign2.MaterialDesignI;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Provides consistently styled application dialogs.
 */
public final class DialogManager {

    private final Window owner;
    private final ThemeManager themeManager;
    private final AnimationManager animationManager;

    /**
     * Constructs the dialog manager.
     *
     * @param owner the parent application window
     * @param themeManager the theme manager
     * @param animationManager the animation manager
     */
    public DialogManager(
            Window owner,
            ThemeManager themeManager,
            AnimationManager animationManager) {

        this.owner = owner;
        this.themeManager = themeManager;
        this.animationManager = animationManager;
    }

    /**
     * Displays a confirmation dialog.
     *
     * @param title the dialog title
     * @param message the confirmation message
     * @return true if the user confirms
     */
    public boolean confirm(String title, String message) {

        return showConfirmation(
                title, message, "Confirm", false);
    }

    /**
     * Displays a destructive-operation confirmation dialog.
     *
     * @param title the dialog title
     * @param message the confirmation message
     * @return true if the user confirms deletion
     */
    public boolean confirmDelete(
            String title, String message) {

        return showConfirmation(
                title, message, "Delete", true);
    }

    /**
     * Displays a configurable confirmation dialog.
     *
     * @param title the dialog title
     * @param message the dialog message
     * @param actionText the confirmation button text
     * @param destructive whether the operation is destructive
     * @return true if confirmed
     */
    private boolean showConfirmation(
            String title,
            String message,
            String actionText,
            boolean destructive) {

        AtomicBoolean confirmed = new AtomicBoolean(false);

        Stage stage = createStage(title);

        var icon = IconFactory.create(
                MaterialDesignA.ALERT_CIRCLE,
                32,
                destructive ? "danger-icon" : "warning-icon"
        );

        Label messageLabel = new Label(message);
        messageLabel.setWrapText(true);

        HBox content = new HBox(16, icon, messageLabel);
        content.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(messageLabel, Priority.ALWAYS);

        Button cancelButton = createButton(
                "Cancel", "secondary-button");

        Button confirmButton = createButton(
                actionText,
                destructive ? "danger-button" : "primary-button"
        );

        cancelButton.setCancelButton(true);

        if (!destructive) {

            confirmButton.setDefaultButton(true);
        }

        cancelButton.setOnAction(event -> stage.close());

        confirmButton.setOnAction(event -> {

            confirmed.set(true);
            stage.close();
        });

        VBox root = createLayout(
                stage,
                title,
                content,
                createFooter(cancelButton, confirmButton)
        );

        showStage(stage, root, 460);

        return confirmed.get();
    }

    /**
     * Displays an informational dialog.
     *
     * @param title the dialog title
     * @param message the dialog message
     */
    public void information(String title, String message) {

        showMessage(title, message, false);
    }

    /**
     * Displays an error dialog.
     *
     * @param title the dialog title
     * @param message the error message
     */
    public void error(String title, String message) {

        showMessage(title, message, true);
    }

    /**
     * Displays an informational or error message.
     *
     * @param title the dialog title
     * @param message the dialog message
     * @param error whether the message represents an error
     */
    private void showMessage(
            String title,
            String message,
            boolean error) {

        Stage stage = createStage(title);

        var icon = error
                ? IconFactory.create(
                MaterialDesignC.CLOSE_CIRCLE,
                32,
                "danger-icon")
                : IconFactory.create(
                MaterialDesignI.INFORMATION,
                32,
                "primary-icon");

        Label messageLabel = new Label(message);
        messageLabel.setWrapText(true);

        HBox content = new HBox(16, icon, messageLabel);
        content.setAlignment(Pos.CENTER_LEFT);

        Button closeButton = createButton(
                "Close", "primary-button");

        closeButton.setDefaultButton(true);
        closeButton.setCancelButton(true);

        closeButton.setOnAction(event -> stage.close());

        VBox root = createLayout(
                stage,
                title,
                content,
                createFooter(closeButton)
        );

        showStage(stage, root, 460);
    }

    /**
     * Displays a custom form and returns its submitted value.
     *
     * @param title the dialog title
     * @param form the form content
     * @param width the preferred dialog width
     * @param submitAction the form validation and result supplier
     * @param <T> the submitted value type
     * @return the submitted value, or empty if cancelled
     */
    public <T> Optional<T> showForm(
            String title,
            Node form,
            double width,
            Supplier<T> submitAction) {

        Stage stage = createStage(title);

        AtomicReference<T> result = new AtomicReference<>();

        Label errorLabel = new Label();
        errorLabel.setWrapText(true);
        errorLabel.getStyleClass().add("dialog-error");

        errorLabel.setVisible(false);
        errorLabel.managedProperty().bind(
                errorLabel.visibleProperty());

        ScrollPane scrollPane = new ScrollPane(form);

        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER);

        scrollPane.setMaxHeight(520);

        VBox content = new VBox(
                12, scrollPane, errorLabel);

        Button cancelButton = createButton(
                "Cancel", "secondary-button");

        Button saveButton = createButton(
                "Save changes", "primary-button");

        cancelButton.setCancelButton(true);

        cancelButton.setOnAction(event -> stage.close());

        saveButton.setOnAction(event -> {

            try {

                T value = submitAction.get();

                if (value == null) {

                    throw new IllegalArgumentException(
                            "No form result was provided.");
                }

                result.set(value);

                stage.close();

            } catch (RuntimeException e) {

                errorLabel.setText(
                        e.getMessage() == null
                                ? "Unable to submit the form."
                                : e.getMessage());

                errorLabel.setVisible(true);

                stage.sizeToScene();
            }
        });

        VBox root = createLayout(
                stage,
                title,
                content,
                createFooter(cancelButton, saveButton)
        );

        showStage(stage, root, width);

        return Optional.ofNullable(result.get());
    }

    /**
     * Displays read-only custom content.
     *
     * @param title the dialog title
     * @param content the dialog content
     * @param width the preferred dialog width
     */
    public void showDetails(
            String title,
            Node content,
            double width) {

        Stage stage = createStage(title);

        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);
        scrollPane.setMaxHeight(560);

        Button closeButton = createButton(
                "Close", "primary-button");

        closeButton.setCancelButton(true);

        closeButton.setOnAction(event -> stage.close());

        VBox root = createLayout(
                stage,
                title,
                scrollPane,
                createFooter(closeButton)
        );

        showStage(stage, root, width);
    }

    /**
     * Creates a modal dialog stage.
     *
     * @param title the dialog title
     * @return the configured stage
     */
    private Stage createStage(String title) {

        Stage stage = new Stage();

        stage.initOwner(owner);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initStyle(StageStyle.UNDECORATED);

        stage.setTitle(title);
        stage.setResizable(false);

        return stage;
    }

    /**
     * Creates the standard dialog layout.
     *
     * @param stage the dialog stage
     * @param title the dialog title
     * @param content the dialog content
     * @param footer the dialog footer
     * @return the complete dialog layout
     */
    private VBox createLayout(
            Stage stage,
            String title,
            Node content,
            HBox footer) {

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("dialog-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeButton = new Button();

        closeButton.setGraphic(
                IconFactory.create(MaterialDesignC.CLOSE, 20));

        closeButton.getStyleClass().add("icon-button");

        closeButton.setOnAction(event -> stage.close());

        HBox header = new HBox(
                10, titleLabel, spacer, closeButton);

        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("dialog-header");

        VBox body = new VBox(content);
        body.getStyleClass().add("dialog-body");

        VBox root = new VBox(header, body, footer);

        root.getStyleClass().add("custom-dialog");

        return root;
    }

    /**
     * Creates a dialog footer containing action buttons.
     *
     * @param buttons the footer buttons
     * @return the dialog footer
     */
    private HBox createFooter(Button... buttons) {

        HBox footer = new HBox(10, buttons);

        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(16, 24, 16, 24));

        footer.getStyleClass().add("dialog-footer");

        return footer;
    }

    /**
     * Creates a styled dialog button.
     *
     * @param text the button text
     * @param styleClass the button style class
     * @return the configured button
     */
    private Button createButton(
            String text, String styleClass) {

        Button button = new Button(text);

        button.getStyleClass().add(styleClass);

        animationManager.installButtonFeedback(button);

        return button;
    }

    /**
     * Configures and displays a modal dialog.
     *
     * @param stage the dialog stage
     * @param root the dialog layout
     * @param width the preferred dialog width
     */
    private void showStage(
            Stage stage,
            VBox root,
            double width) {

        root.setPrefWidth(width);

        Scene scene = new Scene(root);

        themeManager.registerScene(scene);

        scene.setOnKeyPressed(event -> {

            if (event.getCode() == KeyCode.ESCAPE) {

                stage.close();
                event.consume();
            }
        });

        stage.setScene(scene);

        stage.setOnShown(event -> {

            stage.centerOnScreen();

            animationManager.dialogEnter(root);
        });

        stage.setOnHidden(
                event -> animationManager.stop(root));

        stage.showAndWait();
    }
}