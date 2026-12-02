package com.hotel.gui;

/**
 * Defines the available application pages.
 */
public enum Page {

    DASHBOARD("Dashboard", "Overview of hotel operations"),
    HOTELS("Hotels", "Manage hotels and their associated records"),
    ROOM_TYPES("Room Types", "Manage room categories and pricing"),
    ROOMS("Rooms", "Manage rooms and availability"),
    GUESTS("Guests", "Manage guest information"),
    RESERVATIONS("Reservations", "Manage bookings and room assignments"),
    PAYMENTS("Payments", "Manage reservation payments"),
    EMPLOYEES("Employees", "Manage hotel employees"),
    SETTINGS("Settings", "Customize your application experience");

    private final String title;
    private final String description;

    /**
     * Constructs a page definition.
     *
     * @param title the page title
     * @param description the page description
     */
    Page(String title, String description) {

        this.title = title;
        this.description = description;
    }

    /**
     * Returns the page title.
     *
     * @return the title
     */
    public String getTitle() {

        return title;
    }

    /**
     * Returns the page description.
     *
     * @return the description
     */
    public String getDescription() {

        return description;
    }
}