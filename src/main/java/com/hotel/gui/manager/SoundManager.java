package com.hotel.gui.manager;

import com.hotel.gui.state.SettingsState;

import javafx.scene.media.AudioClip;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

/**
 * Manages application notification sounds.
 */
public final class SoundManager {

    private final SettingsState settingsState;

    private final Map<SoundType, AudioClip> sounds =
            new EnumMap<>(SoundType.class);

    /**
     * Constructs the sound manager and loads sound resources.
     *
     * @param settingsState the application settings state
     */
    public SoundManager(SettingsState settingsState) {

        this.settingsState = settingsState;

        loadSounds();

        settingsState.settingsProperty().addListener(
                (observable, oldSettings, newSettings) -> {

                    if (!newSettings.soundsEnabled()) {

                        stopAll();
                    }
                });
    }

    /**
     * Loads all supported notification sounds.
     */
    private void loadSounds() {

        for (SoundType type : SoundType.values()) {

            URL resource = SoundManager.class.getResource(
                    "/sounds/" + type.getFileName());

            if (resource == null) {
                continue;
            }

            try {

                AudioClip clip =
                        new AudioClip(resource.toExternalForm());

                sounds.put(type, clip);

            } catch (RuntimeException e) {

                System.err.println(
                        "Unable to load sound: "
                                + type.getFileName());
            }
        }
    }

    /**
     * Plays the specified notification sound.
     *
     * @param type the notification sound type
     */
    public void play(SoundType type) {

        if (!settingsState.getSettings().soundsEnabled()) {
            return;
        }

        AudioClip clip = sounds.get(type);

        if (clip != null) {

            stopAll();

            clip.play(
                    settingsState.getSettings().soundVolume());
        }
    }

    /**
     * Plays the success notification sound.
     */
    public void success() {

        play(SoundType.SUCCESS);
    }

    /**
     * Plays the error notification sound.
     */
    public void error() {

        play(SoundType.ERROR);
    }

    /**
     * Plays the warning notification sound.
     */
    public void warning() {

        play(SoundType.WARNING);
    }

    /**
     * Plays the information notification sound.
     */
    public void information() {

        play(SoundType.INFORMATION);
    }

    /**
     * Stops all currently playing sounds.
     */
    public void stopAll() {

        for (AudioClip clip : sounds.values()) {

            clip.stop();
        }
    }
}