package com.hotel.config;

import com.hotel.model.Theme;

/**
 * Represents the application's persistent user preferences.
 */
public record ApplicationSettings(
        Theme theme,
        boolean animationsEnabled,
        boolean soundsEnabled,
        double soundVolume,
        boolean sidebarCollapsed,
        boolean startMaximized,
        boolean showStartupScreen,
        boolean autoRefreshEnabled,
        int autoRefreshInterval,
        int interfaceScale
) {

    /**
     * Checks whether a percentage is supported.
     * @param scale the percentage
     * @return whether the percentage is supported
     */
    public static boolean isSupportedScale(int scale) {
        return scale == 90 || scale == 100 || scale == 110
                || scale == 125 || scale == 150;
    }

    /**
     * Returns the default application settings.
     *
     * @return default settings
     */
    public static ApplicationSettings defaults() {

        return new ApplicationSettings(
                Theme.LIGHT,
                true,
                true,
                0.40,
                false,
                true,
                true,
                true,
                60,
                100
        );
    }
}