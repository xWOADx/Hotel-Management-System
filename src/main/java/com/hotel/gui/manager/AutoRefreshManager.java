package com.hotel.gui.manager;

import com.hotel.gui.state.SettingsState;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

/**
 * Periodically refreshes application data according
 * to the user's application settings.
 */
public final class AutoRefreshManager {

    private final SettingsState settingsState;
    private final DataManager dataManager;
    private final TaskManager taskManager;
    private final NotificationManager notificationManager;

    private Timeline timeline;

    private boolean started;

    /**
     * Constructs the automatic refresh manager.
     *
     * @param settingsState the application settings state
     * @param dataManager the application data manager
     * @param taskManager the background task manager
     * @param notificationManager the notification manager
     */
    public AutoRefreshManager(
            SettingsState settingsState,
            DataManager dataManager,
            TaskManager taskManager,
            NotificationManager notificationManager) {

        this.settingsState = settingsState;
        this.dataManager = dataManager;
        this.taskManager = taskManager;
        this.notificationManager = notificationManager;

        settingsState.settingsProperty().addListener(
                (observable, oldSettings, newSettings) -> {

                    if (started
                            && (oldSettings.autoRefreshEnabled()
                            != newSettings.autoRefreshEnabled()

                            || oldSettings.autoRefreshInterval()
                            != newSettings.autoRefreshInterval())) {

                        configure();
                    }
                });
    }

    /**
     * Starts automatic refreshing according to settings.
     */
    public void start() {

        started = true;

        configure();
    }

    /**
     * Configures the periodic refresh timer.
     */
    private void configure() {

        stopTimer();

        var settings = settingsState.getSettings();

        if (!settings.autoRefreshEnabled()) {

            return;
        }

        timeline = new Timeline(

                new KeyFrame(

                        Duration.seconds(
                                settings.autoRefreshInterval()),

                        event -> refresh()
                )
        );

        timeline.setCycleCount(Animation.INDEFINITE);

        timeline.play();
    }

    /**
     * Refreshes data when no other operation is active.
     */
    private void refresh() {

        if (!dataManager.getData().isLoaded()
                || dataManager.isLoading()
                || taskManager.isBusy()) {

            return;
        }

        dataManager.refresh(

                () -> {},

                error -> notificationManager.warning(
                        "Automatic refresh failed. "
                                + "The last loaded data remains available.")
        );
    }

    /**
     * Stops the current refresh timer.
     */
    private void stopTimer() {

        if (timeline != null) {

            timeline.stop();

            timeline = null;
        }
    }

    /**
     * Stops automatic refreshing.
     */
    public void stop() {

        started = false;

        stopTimer();
    }
}