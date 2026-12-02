package com.hotel.dto;

import java.math.BigDecimal;

/**
 * Represents the primary dashboard statistics.
 */
public record DashboardStatistics(
        long totalHotels,
        long totalRooms,
        long operationalRooms,
        long occupiedRooms,
        long availableRooms,
        long totalGuests,
        long totalEmployees,
        long activeReservations,
        long todayCheckIns,
        long todayCheckOuts,
        BigDecimal totalRevenue,
        BigDecimal monthlyRevenue
) {

    /**
     * Calculates the occupancy percentage of operational rooms.
     *
     * @return the occupancy percentage
     */
    public double occupancyRate() {

        return operationalRooms == 0
                ? 0.0
                : occupiedRooms * 100.0 / operationalRooms;
    }
}