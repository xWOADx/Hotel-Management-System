package com.hotel.gui.state;

import com.hotel.dto.*;

import java.util.List;

/**
 * Represents the statistics displayed by the dashboard.
 *
 * @param statistics the general dashboard statistics
 * @param monthlyRevenue the monthly revenue records
 * @param reservationStatuses the reservation status counts
 * @param roomStatuses the room status counts
 * @param hotelStatistics the hotel performance statistics
 */
public record DashboardSnapshot(

        DashboardStatistics statistics,
        List<MonthlyRevenue> monthlyRevenue,
        List<StatusCount> reservationStatuses,
        List<StatusCount> roomStatuses,
        List<HotelStatistics> hotelStatistics

) {

    /**
     * Constructs an immutable dashboard snapshot.
     */
    public DashboardSnapshot {

        monthlyRevenue = List.copyOf(monthlyRevenue);

        reservationStatuses = List.copyOf(reservationStatuses);

        roomStatuses = List.copyOf(roomStatuses);

        hotelStatistics = List.copyOf(hotelStatistics);
    }
}