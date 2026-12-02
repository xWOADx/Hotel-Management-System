package com.hotel.gui.manager;

import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;

import com.hotel.gui.state.SettingsState;
import com.hotel.model.Theme;

import javafx.application.Application;
import javafx.scene.Scene;

import java.util.Objects;

/**
 * Manages application themes and global stylesheets.
 */
public final class ThemeManager {

    private final SettingsState settingsState;

    /**
     * Constructs the theme manager.
     *
     * @param settingsState the application settings state
     */
    public ThemeManager(SettingsState settingsState) {

        this.settingsState = settingsState;

        applyTheme(settingsState.getSettings().theme());

        settingsState.settingsProperty().addListener(
                (observable, oldSettings, newSettings) -> {

                    if (oldSettings.theme() != newSettings.theme()) {

                        applyTheme(newSettings.theme());
                    }
                });
    }

    /**
     * Applies the selected application theme.
     *
     * @param theme the selected theme
     */
    public void applyTheme(Theme theme) {

        String stylesheet = switch (theme) {

            case LIGHT -> new PrimerLight().getUserAgentStylesheet();

            case DARK -> new PrimerDark().getUserAgentStylesheet();
        };

        Application.setUserAgentStylesheet(stylesheet);
    }

    /**
     * Registers a scene with the application design system.
     *
     * @param scene the scene to register
     */
    public void registerScene(Scene scene) {

        String stylesheet = resource("/css/application.css");

        if (!scene.getStylesheets().contains(stylesheet)) {

            scene.getStylesheets().add(stylesheet);
        }

        applySceneTheme(
                scene, settingsState.getSettings().theme());

        applyInterfaceScale(scene, settingsState.getSettings().interfaceScale());

        var sceneReference =
                new java.lang.ref.WeakReference<>(scene);

        settingsState.settingsProperty().addListener(
                new javafx.beans.value.ChangeListener<
                        com.hotel.config.ApplicationSettings>() {

                    @Override
                    public void changed(
                            javafx.beans.value.ObservableValue<
                                    ? extends com.hotel.config.ApplicationSettings>
                                    observable,
                            com.hotel.config.ApplicationSettings oldSettings,
                            com.hotel.config.ApplicationSettings newSettings) {

                        Scene target = sceneReference.get();

                        if (target == null) {

                            observable.removeListener(this);

                        } else {
                            if (oldSettings.theme() != newSettings.theme()) {
                                applySceneTheme(target, newSettings.theme());
                            }
                            if (oldSettings.interfaceScale() != newSettings.interfaceScale()
                                    || oldSettings.theme() != newSettings.theme()) {
                                applyInterfaceScale(target, newSettings.interfaceScale());
                            }
                        }
                    }
                });
    }

    /**
     * Applies theme-specific styling to a scene.
     *
     * @param scene the target scene
     * @param theme the selected theme
     */
    private void applySceneTheme(Scene scene, Theme theme) {

        scene.getStylesheets().removeAll(
                resource("/css/themes/light.css"),
                resource("/css/themes/dark.css")
        );

        String stylesheet = switch (theme) {

            case LIGHT -> "/css/themes/light.css";

            case DARK -> "/css/themes/dark.css";
        };

        scene.getStylesheets().add(resource(stylesheet));
    }

    /**
     * Applies the selected typography scale after the theme stylesheet.
     * @param scene the target scene
     * @param scale the percentage
     */
    private void applyInterfaceScale(Scene scene, int scale) {
        for (int option : new int[]{90, 110, 125, 150}) {
            scene.getStylesheets().remove(resource("/css/scales/scale-" + option + ".css"));
        }
        if (scale != 100) {
            scene.getStylesheets().add(resource("/css/scales/scale-" + scale + ".css"));
        }
    }

    /**
     * Resolves a stylesheet resource.
     *
     * @param path the resource path
     * @return the resource URL
     */
    private String resource(String path) {

        return Objects.requireNonNull(
                ThemeManager.class.getResource(path),
                "Missing resource: " + path
        ).toExternalForm();
    }
}