package com.hotel.gui;

import com.hotel.app.ApplicationContext;
import com.hotel.gui.manager.*;
import com.hotel.gui.state.ApplicationData;
import com.hotel.gui.state.SettingsState;

import javafx.stage.Stage;

/**
 * Provides shared graphical application dependencies.
 */
public final class GuiContext implements AutoCloseable {

    private final ApplicationContext applicationContext;

    private final SettingsState settingsState;
    private final ApplicationData applicationData;

    private final ThemeManager themeManager;
    private final AnimationManager animationManager;
    private final SoundManager soundManager;
    private final NotificationManager notificationManager;
    private final DialogManager dialogManager;
    private final TaskManager taskManager;
    private final DataManager dataManager;
    private final AutoRefreshManager autoRefreshManager;

    /**
     * Initializes the graphical application dependencies.
     *
     * @param stage the primary application stage
     * @param applicationContext the application service context
     */
    public GuiContext(
            Stage stage,
            ApplicationContext applicationContext) {

        this.applicationContext = applicationContext;

        settingsState = new SettingsState(
                applicationContext.getSettingsService());

        applicationData = new ApplicationData();

        themeManager = new ThemeManager(settingsState);

        animationManager = new AnimationManager(settingsState);

        soundManager = new SoundManager(settingsState);

        notificationManager = new NotificationManager(
                animationManager, soundManager);

        dialogManager = new DialogManager(
                stage, themeManager, animationManager);

        taskManager = new TaskManager();

        dataManager = new DataManager(
                applicationContext,
                applicationData,
                taskManager);

        autoRefreshManager = new AutoRefreshManager(
                settingsState,
                dataManager,
                taskManager,
                notificationManager);
    }

    /** @return the application service context */
    public ApplicationContext getApplicationContext() {

        return applicationContext;
    }

    /** @return the application settings state */
    public SettingsState getSettingsState() {

        return settingsState;
    }

    /** @return the shared application data */
    public ApplicationData getApplicationData() {

        return applicationData;
    }

    /** @return the theme manager */
    public ThemeManager getThemeManager() {

        return themeManager;
    }

    /** @return the animation manager */
    public AnimationManager getAnimationManager() {

        return animationManager;
    }

    /** @return the sound manager */
    public SoundManager getSoundManager() {

        return soundManager;
    }

    /** @return the notification manager */
    public NotificationManager getNotificationManager() {

        return notificationManager;
    }

    /** @return the dialog manager */
    public DialogManager getDialogManager() {

        return dialogManager;
    }

    /** @return the background task manager */
    public TaskManager getTaskManager() {

        return taskManager;
    }

    /** @return the application data manager */
    public DataManager getDataManager() {

        return dataManager;
    }

    /** @return the automatic refresh manager */
    public AutoRefreshManager getAutoRefreshManager() {

        return autoRefreshManager;
    }

    /**
     * Releases graphical application resources.
     */
    @Override
    public void close() {

        autoRefreshManager.stop();

        dataManager.cancel();

        notificationManager.clear();

        soundManager.stopAll();

        taskManager.close();
    }
}