package com.hotel.gui.state;

import com.hotel.dto.*;
import com.hotel.model.*;

import java.util.List;

/**
 * Represents an immutable snapshot of application data
 * retrieved from the database.
 *
 * @param hotels the hotel records
 * @param hotelPhones the hotel phone numbers
 * @param roomTypes the room type records
 * @param rooms the room records
 * @param guests the guest records
 * @param reservations the reservation records
 * @param reservationRooms the room assignments
 * @param payments the payment records
 * @param employees the employee records
 * @param dashboardStatistics the dashboard statistics
 * @param monthlyRevenue the monthly revenue statistics
 * @param reservationStatusCounts the reservation status counts
 * @param roomStatusCounts the room status counts
 * @param hotelStatistics the individual hotel statistics
 */
public record ApplicationDataSnapshot(

        List<Hotel> hotels,
        List<HotelPhone> hotelPhones,
        List<RoomType> roomTypes,
        List<Room> rooms,
        List<Guest> guests,
        List<Reservation> reservations,
        List<ReservationRoom> reservationRooms,
        List<Payment> payments,
        List<Employee> employees,

        DashboardStatistics dashboardStatistics,
        List<MonthlyRevenue> monthlyRevenue,
        List<StatusCount> reservationStatusCounts,
        List<StatusCount> roomStatusCounts,
        List<HotelStatistics> hotelStatistics

) {

    /**
     * Constructs an immutable application data snapshot.
     */
    public ApplicationDataSnapshot {

        hotels = List.copyOf(hotels);
        hotelPhones = List.copyOf(hotelPhones);
        roomTypes = List.copyOf(roomTypes);
        rooms = List.copyOf(rooms);
        guests = List.copyOf(guests);
        reservations = List.copyOf(reservations);
        reservationRooms = List.copyOf(reservationRooms);
        payments = List.copyOf(payments);
        employees = List.copyOf(employees);

        monthlyRevenue = List.copyOf(monthlyRevenue);
        reservationStatusCounts =
                List.copyOf(reservationStatusCounts);
        roomStatusCounts =
                List.copyOf(roomStatusCounts);
        hotelStatistics = List.copyOf(hotelStatistics);
    }
}