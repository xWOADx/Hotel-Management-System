package com.hotel.gui.component;

import com.hotel.gui.GuiContext;

import javafx.beans.binding.Bindings;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Displays application startup and database loading progress.
 */
public final class SplashScreen extends VBox {

    private final GuiContext context;

    private final ProgressBar progressBar =
            new ProgressBar();

    private final Label statusLabel = new Label();

    private final Label percentageLabel = new Label();

    private final Label errorLabel = new Label();

    private final HBox actions = new HBox(12);

    private final Button retryButton = new Button("Retry");

    private final Button exitButton = new Button("Exit");

    /**
     * Constructs the application startup screen.
     *
     * @param context the graphical application context
     * @param onRetry the loading retry action
     * @param onExit the application exit action
     */
    public SplashScreen(
            GuiContext context,
            Runnable onRetry,
            Runnable onExit) {

        this.context = context;

        getStyleClass().add("splash-screen");

        setAlignment(Pos.CENTER);

        build(onRetry, onExit);

        showLoading();
    }

    /**
     * Builds the startup interface.
     *
     * @param onRetry the retry action
     * @param onExit the exit action
     */
    private void build(
            Runnable onRetry, Runnable onExit) {

        Label logo = new Label("A");

        logo.getStyleClass().add("splash-logo");

        Label title = new Label("AUREL");

        title.getStyleClass().add("splash-title");

        Label subtitle =
                new Label("HOTEL MANAGEMENT SYSTEM");

        subtitle.getStyleClass().add("splash-subtitle");

        progressBar.setPrefWidth(340);

        progressBar.getStyleClass().add("splash-progress");

        statusLabel.getStyleClass().add("splash-status");

        percentageLabel.getStyleClass().add("splash-status");

        errorLabel.getStyleClass().add("splash-error");

        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(440);

        errorLabel.setAlignment(Pos.CENTER);

        errorLabel.visibleProperty().bind(
                errorLabel.textProperty().isNotEmpty());

        errorLabel.managedProperty().bind(
                errorLabel.visibleProperty());

        retryButton.getStyleClass().add("primary-button");

        exitButton.getStyleClass().add("secondary-button");

        retryButton.setOnAction(event -> {

            showLoading();

            onRetry.run();
        });

        exitButton.setOnAction(event -> onExit.run());

        actions.setAlignment(Pos.CENTER);

        actions.getChildren().addAll(
                exitButton, retryButton);

        actions.managedProperty().bind(
                actions.visibleProperty());

        Label version = new Label("Version 1.0");

        version.getStyleClass().add("splash-version");

        getChildren().addAll(
                logo,
                title,
                subtitle,
                progressBar,
                percentageLabel,
                statusLabel,
                errorLabel,
                actions,
                version);
    }

    /**
     * Displays the current loading progress.
     */
    public void showLoading() {

        progressBar.progressProperty().unbind();

        statusLabel.textProperty().unbind();

        percentageLabel.textProperty().unbind();

        errorLabel.setText("");

        actions.setVisible(false);

        progressBar.progressProperty().bind(
                context.getDataManager().progressProperty());

        statusLabel.textProperty().bind(
                context.getDataManager().messageProperty());

        percentageLabel.textProperty().bind(
                Bindings.createStringBinding(

                        () -> {

                            double progress =
                                    context.getDataManager()
                                            .progressProperty().get();

                            return progress < 0
                                    ? "Initializing..."
                                    : Math.round(progress * 100) + "%";
                        },

                        context.getDataManager().progressProperty()
                ));
    }

    /**
     * Displays a startup failure and recovery actions.
     *
     * @param error the loading failure
     */
    public void showFailure(Throwable error) {

        progressBar.progressProperty().unbind();

        statusLabel.textProperty().unbind();

        percentageLabel.textProperty().unbind();

        progressBar.setProgress(0);

        percentageLabel.setText("");

        statusLabel.setText("Initialization failed");

        errorLabel.setText(
                "Unable to load application data. "
                        + "Check the database connection and repository configuration, "
                        + "then try again.");

        actions.setVisible(true);

        error.printStackTrace();
    }
}