package com.hotel.gui.manager;

import com.hotel.config.ApplicationSettings;
import com.hotel.gui.GuiContext;
import com.hotel.gui.Page;
import com.hotel.model.Theme;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;

/**
 * Registers global application keyboard shortcuts.
 */
public final class KeyboardShortcutManager {

    private final GuiContext context;

    private final NavigationManager navigationManager;

    /**
     * Constructs the keyboard shortcut manager.
     *
     * @param context the graphical application context
     * @param navigationManager the page navigation manager
     */
    public KeyboardShortcutManager(
            GuiContext context,
            NavigationManager navigationManager) {

        this.context = context;

        this.navigationManager = navigationManager;
    }

    /**
     * Registers application shortcuts on a scene.
     *
     * @param scene the application scene
     */
    public void register(Scene scene) {

        registerPage(scene, KeyCode.DIGIT1, Page.DASHBOARD);

        registerPage(scene, KeyCode.DIGIT2, Page.HOTELS);

        registerPage(scene, KeyCode.DIGIT3, Page.ROOM_TYPES);

        registerPage(scene, KeyCode.DIGIT4, Page.ROOMS);

        registerPage(scene, KeyCode.DIGIT5, Page.GUESTS);

        registerPage(scene, KeyCode.DIGIT6, Page.RESERVATIONS);

        registerPage(scene, KeyCode.DIGIT7, Page.PAYMENTS);

        registerPage(scene, KeyCode.DIGIT8, Page.EMPLOYEES);

        registerPage(scene, KeyCode.DIGIT9, Page.SETTINGS);

        scene.getAccelerators().put(

                new KeyCodeCombination(KeyCode.F5),

                this::refresh
        );

        scene.getAccelerators().put(

                new KeyCodeCombination(

                        KeyCode.T,

                        KeyCombination.SHORTCUT_DOWN,

                        KeyCombination.SHIFT_DOWN
                ),

                this::toggleTheme
        );
    }

    /**
     * Registers a page navigation shortcut.
     *
     * @param scene the application scene
     * @param key the shortcut key
     * @param page the destination page
     */
    private void registerPage(
            Scene scene,
            KeyCode key,
            Page page) {

        scene.getAccelerators().put(

                new KeyCodeCombination(

                        key,

                        KeyCombination.ALT_DOWN
                ),

                () -> navigationManager.navigate(page)
        );
    }

    /**
     * Requests a manual database synchronization.
     */
    private void refresh() {

        if (context.getTaskManager().isBusy()

                || context.getDataManager().isLoading()) {

            return;
        }

        context.getDataManager().refresh(

                () -> context.getNotificationManager()
                        .success("Database records refreshed."),

                error -> context.getNotificationManager()
                        .error("Unable to refresh database records.")
        );
    }

    /**
     * Switches between the light and dark themes.
     */
    private void toggleTheme() {

        ApplicationSettings current =
                context.getSettingsState().getSettings();

        Theme next = current.theme() == Theme.LIGHT

                ? Theme.DARK

                : Theme.LIGHT;

        ApplicationSettings updated =
                new ApplicationSettings(

                        next,

                        current.animationsEnabled(),

                        current.soundsEnabled(),

                        current.soundVolume(),

                        current.sidebarCollapsed(),

                        current.startMaximized(),

                        current.showStartupScreen(),

                        current.autoRefreshEnabled(),

                        current.autoRefreshInterval(),
                        current.interfaceScale()
                );

        try {

            context.getSettingsState().update(updated);

        } catch (RuntimeException e) {

            context.getNotificationManager().error(
                    "Unable to change the application theme.");
        }
    }
}