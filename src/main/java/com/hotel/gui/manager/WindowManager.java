package com.hotel.gui.manager;

import com.hotel.controller.MainController;
import com.hotel.gui.GuiContext;
import com.hotel.gui.component.SplashScreen;
import com.hotel.gui.util.BrandAssets;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Manages application startup and the main window.
 */
public final class WindowManager {

    private final Stage stage;
    private final GuiContext context;

    private MainController mainController;
    private SplashScreen splashScreen;

    /**
     * Constructs the application window manager.
     *
     * @param stage the primary application stage
     * @param context the graphical application context
     */
    public WindowManager(Stage stage, GuiContext context) {
        this.stage = stage;
        this.context = context;
    }

    /**
     * Starts the graphical application.
     */
    public void start() {

        stage.setTitle(BrandAssets.APPLICATION_TITLE);

        stage.getIcons().setAll(
                BrandAssets.createWindowIcon(16),
                BrandAssets.createWindowIcon(32),
                BrandAssets.createWindowIcon(64),
                BrandAssets.createWindowIcon(128)
        );

        if (context.getSettingsState()
                .getSettings().showStartupScreen()) {

            showSplashScreen();

        } else {

            showMinimalLoadingScreen();
        }

        loadData();
    }

    /**
     * Displays the branded startup screen.
     */
    private void showSplashScreen() {

        splashScreen = new SplashScreen(
                context,
                this::retryLoading,
                stage::close
        );

        Scene scene = new Scene(splashScreen, 620, 420);

        context.getThemeManager().registerScene(scene);

        stage.setScene(scene);
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show();
    }

    /**
     * Displays a minimal startup loading screen.
     */
    private void showMinimalLoadingScreen() {

        ProgressIndicator progress = new ProgressIndicator();

        Label message = new Label("Loading application data...");

        VBox root = new VBox(20, progress, message);

        root.setAlignment(Pos.CENTER);

        Scene scene = new Scene(root, 420, 220);

        context.getThemeManager().registerScene(scene);

        stage.setScene(scene);
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show();
    }

    /**
     * Loads existing database records.
     */
    private void loadData() {

        context.getDataManager().loadInitialData(
                this::showMainWindow,
                this::handleLoadingFailure
        );
    }

    /**
     * Retries the application initialization.
     */
    private void retryLoading() {

        showSplashScreen();

        loadData();
    }

    /**
     * Handles an application initialization failure.
     *
     * @param error the initialization error
     */
    private void handleLoadingFailure(Throwable error) {

        if (splashScreen == null) {
            showSplashScreen();
        }

        splashScreen.showFailure(error);
    }

    /**
     * Creates and displays the main application window.
     */
    private void showMainWindow() {

        mainController = new MainController(context);

        Scene scene = new Scene(
                mainController.getRoot(),
                1280,
                800
        );

        context.getThemeManager().registerScene(scene);

        KeyboardShortcutManager shortcuts =
                new KeyboardShortcutManager(
                        context,
                        mainController.getNavigationManager()
                );

        shortcuts.register(scene);

        stage.setScene(scene);

        stage.setResizable(true);

        stage.setMinWidth(1000);
        stage.setMinHeight(650);

        stage.setTitle(BrandAssets.APPLICATION_TITLE);

        stage.setMaximized(
                context.getSettingsState()
                        .getSettings()
                        .startMaximized()
        );

        if (!stage.isMaximized()) {
            stage.centerOnScreen();
        }

        stage.show();

        context.getAutoRefreshManager().start();
    }

    /**
     * Returns the main application controller.
     *
     * @return the main controller
     */
    public MainController getMainController() {
        return mainController;
    }
}