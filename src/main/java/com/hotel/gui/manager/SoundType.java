package com.hotel.gui.manager;

/**
 * Defines the supported application notification sounds.
 */
public enum SoundType {

    SUCCESS("success.wav"),
    ERROR("error.wav"),
    WARNING("warning.wav"),
    INFORMATION("information.wav");

    private final String fileName;

    SoundType(String fileName) {

        this.fileName = fileName;
    }

    /**
     * Returns the sound resource filename.
     *
     * @return the filename
     */
    public String getFileName() {

        return fileName;
    }
}