package com.hotel.gui.state;

import com.hotel.model.Reservation;
import com.hotel.model.ReservationRoom;

import java.util.List;

/**
 * Represents a reservation submission and its room assignments.
 *
 * @param reservation the reservation information
 * @param assignments the selected room assignments
 */
public record ReservationDraft(
        Reservation reservation,
        List<ReservationRoom> assignments
) {

    /**
     * Creates an immutable reservation draft.
     */
    public ReservationDraft {
        assignments = List.copyOf(assignments);
    }
}