package com.hotel.dto;

import com.hotel.model.PaymentMethod;
import com.hotel.model.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents a joined reservation details result,
 * including guest, hotel, room and payment information.
 */
public record ReservationDetails(
        int reservationId,
        String guestName,
        String hotelName,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        ReservationStatus status,
        Integer roomId,
        String roomNumber,
        BigDecimal nightlyRate,
        Integer paymentId,
        BigDecimal paymentAmount,
        PaymentMethod paymentMethod
) {
}