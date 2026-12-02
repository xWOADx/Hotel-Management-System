package com.hotel.gui.state;

import com.hotel.config.ApplicationSettings;
import com.hotel.service.SettingsService;

import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;

/**
 * Maintains the observable application settings state.
 */
public final class SettingsState {

    private final SettingsService settingsService;

    private final ReadOnlyObjectWrapper<ApplicationSettings>
            settings;

    /**
     * Constructs the settings state and loads saved preferences.
     *
     * @param settingsService the settings service
     */
    public SettingsState(SettingsService settingsService) {

        this.settingsService = settingsService;

        this.settings = new ReadOnlyObjectWrapper<>(
                settingsService.load());
    }

    /**
     * Returns the current application settings.
     *
     * @return the current settings
     */
    public ApplicationSettings getSettings() {

        return settings.get();
    }

    /**
     * Returns the observable settings property.
     *
     * @return the read-only settings property
     */
    public ReadOnlyObjectProperty<ApplicationSettings>
    settingsProperty() {

        return settings.getReadOnlyProperty();
    }

    /**
     * Saves and publishes updated application settings.
     *
     * @param updatedSettings the updated settings
     */
    public void update(ApplicationSettings updatedSettings) {

        settingsService.save(updatedSettings);

        settings.set(updatedSettings);
    }

    /**
     * Restores the default application settings.
     */
    public void reset() {

        settings.set(settingsService.reset());
    }
}