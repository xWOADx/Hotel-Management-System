package com.hotel.model;

import java.math.BigDecimal;

public record RoomType(
        int roomTypeId,
        int hotelId,
        String typeName,
        String description,
        int maxOccupancy,
        BigDecimal basePrice
) {
}