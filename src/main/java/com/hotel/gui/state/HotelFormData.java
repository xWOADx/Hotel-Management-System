package com.hotel.gui.state;

import com.hotel.model.Hotel;

import java.util.List;

/**
 * Represents the submitted hotel form data.
 *
 * @param hotel the hotel record
 * @param phoneNumbers the initial hotel phone numbers
 */
public record HotelFormData(
        Hotel hotel,
        List<String> phoneNumbers) {

    /**
     * Constructs immutable hotel form data.
     */
    public HotelFormData {

        phoneNumbers = List.copyOf(phoneNumbers);
    }
}