package com.hotel.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public record Reservation(
        int reservationId,
        int guestId,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        ReservationStatus status,
        int hotelId,
        LocalDateTime reservationDate,
        int numOfAdults,
        int numOfChildren
) {
    public long numberOfNights() {
        return ChronoUnit.DAYS.between(
                checkInDate, checkOutDate
        );
    }
}