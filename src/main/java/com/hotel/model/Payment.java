package com.hotel.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Payment(
        int paymentId,
        int reservationId,
        BigDecimal amount,
        LocalDateTime paymentDate,
        PaymentMethod paymentMethod
) {
}