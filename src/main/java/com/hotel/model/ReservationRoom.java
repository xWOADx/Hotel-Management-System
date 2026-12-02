package com.hotel.model;

import java.math.BigDecimal;

public record ReservationRoom(
        int reservationId,
        int roomId,
        BigDecimal nightlyRate
) {
}