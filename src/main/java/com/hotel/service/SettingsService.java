package com.hotel.service;

import com.hotel.config.ApplicationSettings;
import com.hotel.exception.ValidationException;
import com.hotel.model.Theme;

import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

/**
 * Manages persistent application preferences.
 */
public final class SettingsService {

    private final Preferences preferences =
            Preferences.userRoot()
                    .node("com/hotel/aurel/settings");

    /**
     * Loads the saved application settings.
     *
     * @return the current application settings
     */
    public ApplicationSettings load() {

        ApplicationSettings defaults =
                ApplicationSettings.defaults();

        return new ApplicationSettings(

                loadTheme(defaults.theme()),

                preferences.getBoolean(
                        "animationsEnabled",
                        defaults.animationsEnabled()),

                preferences.getBoolean(
                        "soundsEnabled",
                        defaults.soundsEnabled()),

                loadVolume(defaults.soundVolume()),

                preferences.getBoolean(
                        "sidebarCollapsed",
                        defaults.sidebarCollapsed()),

                preferences.getBoolean(
                        "startMaximized",
                        defaults.startMaximized()),

                preferences.getBoolean(
                        "showStartupScreen",
                        defaults.showStartupScreen()),

                preferences.getBoolean(
                        "autoRefreshEnabled",
                        defaults.autoRefreshEnabled()),

                loadRefreshInterval(
                        defaults.autoRefreshInterval()),

                loadInterfaceScale(defaults.interfaceScale())
        );
    }

    /**
     * Saves the application settings.
     *
     * @param settings the settings to save
     */
    public void save(ApplicationSettings settings) {

        validate(settings);

        preferences.put(
                "theme",
                settings.theme().name());

        preferences.putBoolean(
                "animationsEnabled",
                settings.animationsEnabled());

        preferences.putBoolean(
                "soundsEnabled",
                settings.soundsEnabled());

        preferences.putDouble(
                "soundVolume",
                settings.soundVolume());

        preferences.putBoolean(
                "sidebarCollapsed",
                settings.sidebarCollapsed());

        preferences.putBoolean(
                "startMaximized",
                settings.startMaximized());

        preferences.putBoolean(
                "showStartupScreen",
                settings.showStartupScreen());

        preferences.putBoolean(
                "autoRefreshEnabled",
                settings.autoRefreshEnabled());

        preferences.putInt(
                "autoRefreshInterval",
                settings.autoRefreshInterval());

        preferences.putInt("interfaceScale", settings.interfaceScale());

        flush();
    }

    /**
     * Restores and saves the default settings.
     *
     * @return the restored default settings
     */
    public ApplicationSettings reset() {

        ApplicationSettings defaults =
                ApplicationSettings.defaults();

        save(defaults);

        return defaults;
    }

    /**
     * Loads the saved application theme.
     *
     * @param defaultTheme the fallback theme
     * @return the saved or default theme
     */
    private Theme loadTheme(Theme defaultTheme) {

        String value = preferences.get(
                "theme", defaultTheme.name());

        try {

            return Theme.valueOf(value);

        } catch (IllegalArgumentException e) {

            return defaultTheme;
        }
    }

    /**
     * Loads and validates the saved sound volume.
     *
     * @param defaultVolume the fallback volume
     * @return the sound volume
     */
    private double loadVolume(double defaultVolume) {

        double volume = preferences.getDouble(
                "soundVolume", defaultVolume);

        return Double.isFinite(volume)
                && volume >= 0.0
                && volume <= 1.0
                ? volume
                : defaultVolume;
    }

    /**
     * Loads and validates the refresh interval.
     *
     * @param defaultInterval the fallback interval
     * @return the refresh interval in seconds
     */
    private int loadRefreshInterval(int defaultInterval) {

        int interval = preferences.getInt(
                "autoRefreshInterval", defaultInterval);

        return interval >= 15 && interval <= 300
                ? interval
                : defaultInterval;
    }

    /**
     * Loads a supported interface scale.
     * @param fallback the default percentage
     * @return the saved or default percentage
     */
    private int loadInterfaceScale(int fallback) {
        int scale = preferences.getInt("interfaceScale", fallback);
        return ApplicationSettings.isSupportedScale(scale) ? scale : fallback;
    }

    /**
     * Validates the application settings.
     *
     * @param settings the settings to validate
     */
    private void validate(ApplicationSettings settings) {

        if (settings == null) {

            throw new ValidationException(
                    "Application settings are required.");
        }

        if (!ApplicationSettings.isSupportedScale(settings.interfaceScale())) {
            throw new ValidationException("Unsupported interface scale.");
        }

        if (settings.theme() == null) {

            throw new ValidationException(
                    "Application theme is required.");
        }

        if (!Double.isFinite(settings.soundVolume())
                || settings.soundVolume() < 0.0
                || settings.soundVolume() > 1.0) {

            throw new ValidationException(
                    "Sound volume must be between 0 and 1.");
        }

        if (settings.autoRefreshInterval() < 15
                || settings.autoRefreshInterval() > 300) {

            throw new ValidationException(
                    "Refresh interval must be between "
                            + "15 and 300 seconds.");
        }
    }

    /**
     * Persists pending preference changes.
     */
    private void flush() {

        try {

            preferences.flush();

        } catch (BackingStoreException e) {

            throw new IllegalStateException(
                    "Failed to save application settings.", e);
        }
    }
}