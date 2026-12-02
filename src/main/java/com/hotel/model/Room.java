package com.hotel.model;

public record Room(
        int roomId,
        int hotelId,
        String roomNumber,
        int floor,
        int roomTypeId,
        OperationalStatus operationalStatus
) {
}