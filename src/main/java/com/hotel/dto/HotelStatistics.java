package com.hotel.dto;

import java.math.BigDecimal;

/**
 * Represents operational and financial statistics for a hotel.
 */
public record HotelStatistics(
        int hotelId,
        String hotelName,
        long totalRooms,
        long operationalRooms,
        long occupiedRooms,
        long activeReservations,
        BigDecimal totalRevenue
) {

    /**
     * Calculates the hotel's occupancy percentage.
     *
     * @return the occupancy percentage
     */
    public double occupancyRate() {

        return operationalRooms == 0
                ? 0.0
                : occupiedRooms * 100.0 / operationalRooms;
    }
}