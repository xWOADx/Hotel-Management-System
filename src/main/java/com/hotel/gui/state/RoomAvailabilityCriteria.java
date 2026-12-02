package com.hotel.gui.state;

import java.time.LocalDate;

/**
 * Represents the criteria for a room availability search.
 *
 * @param hotelId the selected hotel identifier
 * @param checkInDate the requested check-in date
 * @param checkOutDate the requested check-out date
 */
public record RoomAvailabilityCriteria(

        int hotelId,

        LocalDate checkInDate,

        LocalDate checkOutDate

) {
}