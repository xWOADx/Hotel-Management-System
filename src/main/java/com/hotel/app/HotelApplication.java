package com.hotel.app;

import com.hotel.gui.GuiContext;
import com.hotel.gui.manager.WindowManager;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Entry point for the AUREL graphical application.
 */
public final class HotelApplication extends Application {

    private GuiContext guiContext;

    /**
     * Initializes the graphical application.
     *
     * @param primaryStage the primary JavaFX stage
     */
    @Override
    public void start(Stage primaryStage) {

        ApplicationContext applicationContext =
                new ApplicationContext();

        guiContext = new GuiContext(
                primaryStage, applicationContext);

        WindowManager windowManager =
                new WindowManager(primaryStage, guiContext);

        windowManager.start();
    }

    /**
     * Releases application resources before termination.
     */
    @Override
    public void stop() {

        if (guiContext != null) {

            guiContext.close();
        }
    }

    /**
     * Launches the graphical application.
     *
     * @param args the command-line arguments
     */
    public static void main(String[] args) {

        launch(args);
    }
}