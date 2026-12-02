package com.hotel.gui.state;

import com.hotel.dto.*;
import com.hotel.model.*;

import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDateTime;

/**
 * Maintains observable application data shared
 * between graphical interface components.
 */
public final class ApplicationData {

    private final ObservableList<Hotel> hotels =
            FXCollections.observableArrayList();

    private final ObservableList<HotelPhone> hotelPhones =
            FXCollections.observableArrayList();

    private final ObservableList<RoomType> roomTypes =
            FXCollections.observableArrayList();

    private final ObservableList<Room> rooms =
            FXCollections.observableArrayList();

    private final ObservableList<Guest> guests =
            FXCollections.observableArrayList();

    private final ObservableList<Reservation> reservations =
            FXCollections.observableArrayList();

    private final ObservableList<ReservationRoom> reservationRooms =
            FXCollections.observableArrayList();

    private final ObservableList<Payment> payments =
            FXCollections.observableArrayList();

    private final ObservableList<Employee> employees =
            FXCollections.observableArrayList();

    private final ObservableList<MonthlyRevenue> monthlyRevenue =
            FXCollections.observableArrayList();

    private final ObservableList<StatusCount> reservationStatusCounts =
            FXCollections.observableArrayList();

    private final ObservableList<StatusCount> roomStatusCounts =
            FXCollections.observableArrayList();

    private final ObservableList<HotelStatistics> hotelStatistics =
            FXCollections.observableArrayList();

    private final ReadOnlyObjectWrapper<DashboardStatistics>
            dashboardStatistics = new ReadOnlyObjectWrapper<>();

    private final ReadOnlyObjectWrapper<LocalDateTime>
            lastRefresh = new ReadOnlyObjectWrapper<>();

    private final ReadOnlyBooleanWrapper loaded =
            new ReadOnlyBooleanWrapper(false);

    private final ReadOnlyLongWrapper revision =
            new ReadOnlyLongWrapper(0);

    /**
     * Constructs an initially empty application data store.
     */
    public ApplicationData() {
    }

    /**
     * Replaces the application data with a retrieved snapshot.
     *
     * @param snapshot the retrieved database snapshot
     */
    public void applySnapshot(ApplicationDataSnapshot snapshot) {

        if (!Platform.isFxApplicationThread()) {

            throw new IllegalStateException(
                    "Application data must be updated on the FX thread.");
        }

        hotels.setAll(snapshot.hotels());
        hotelPhones.setAll(snapshot.hotelPhones());
        roomTypes.setAll(snapshot.roomTypes());
        rooms.setAll(snapshot.rooms());
        guests.setAll(snapshot.guests());
        reservations.setAll(snapshot.reservations());
        reservationRooms.setAll(snapshot.reservationRooms());
        payments.setAll(snapshot.payments());
        employees.setAll(snapshot.employees());

        monthlyRevenue.setAll(snapshot.monthlyRevenue());

        reservationStatusCounts.setAll(
                snapshot.reservationStatusCounts());

        roomStatusCounts.setAll(
                snapshot.roomStatusCounts());

        hotelStatistics.setAll(snapshot.hotelStatistics());

        dashboardStatistics.set(
                snapshot.dashboardStatistics());

        lastRefresh.set(LocalDateTime.now());

        loaded.set(true);

        revision.set(revision.get() + 1);
    }

    /**
     * Returns the observable hotel records.
     *
     * @return the hotel records
     */
    public ObservableList<Hotel> getHotels() {

        return FXCollections.unmodifiableObservableList(hotels);
    }

    /**
     * Returns the observable hotel phone numbers.
     *
     * @return the hotel phone numbers
     */
    public ObservableList<HotelPhone> getHotelPhones() {

        return FXCollections.unmodifiableObservableList(hotelPhones);
    }

    /**
     * Returns the observable room type records.
     *
     * @return the room type records
     */
    public ObservableList<RoomType> getRoomTypes() {

        return FXCollections.unmodifiableObservableList(roomTypes);
    }

    /**
     * Returns the observable room records.
     *
     * @return the room records
     */
    public ObservableList<Room> getRooms() {

        return FXCollections.unmodifiableObservableList(rooms);
    }

    /**
     * Returns the observable guest records.
     *
     * @return the guest records
     */
    public ObservableList<Guest> getGuests() {

        return FXCollections.unmodifiableObservableList(guests);
    }

    /**
     * Returns the observable reservation records.
     *
     * @return the reservation records
     */
    public ObservableList<Reservation> getReservations() {

        return FXCollections.unmodifiableObservableList(reservations);
    }

    /**
     * Returns the observable reservation room assignments.
     *
     * @return the room assignments
     */
    public ObservableList<ReservationRoom> getReservationRooms() {

        return FXCollections.unmodifiableObservableList(reservationRooms);
    }

    /**
     * Returns the observable payment records.
     *
     * @return the payment records
     */
    public ObservableList<Payment> getPayments() {

        return FXCollections.unmodifiableObservableList(payments);
    }

    /**
     * Returns the observable employee records.
     *
     * @return the employee records
     */
    public ObservableList<Employee> getEmployees() {

        return FXCollections.unmodifiableObservableList(employees);
    }

    /**
     * Returns the observable monthly revenue statistics.
     *
     * @return the monthly revenue statistics
     */
    public ObservableList<MonthlyRevenue> getMonthlyRevenue() {

        return FXCollections.unmodifiableObservableList(monthlyRevenue);
    }

    /**
     * Returns the observable reservation status counts.
     *
     * @return the reservation status counts
     */
    public ObservableList<StatusCount> getReservationStatusCounts() {

        return FXCollections.unmodifiableObservableList(
                reservationStatusCounts);
    }

    /**
     * Returns the observable room status counts.
     *
     * @return the room status counts
     */
    public ObservableList<StatusCount> getRoomStatusCounts() {

        return FXCollections.unmodifiableObservableList(roomStatusCounts);
    }

    /**
     * Returns the observable hotel statistics.
     *
     * @return the hotel statistics
     */
    public ObservableList<HotelStatistics> getHotelStatistics() {

        return FXCollections.unmodifiableObservableList(hotelStatistics);
    }

    /**
     * Returns the current dashboard statistics.
     *
     * @return the dashboard statistics
     */
    public DashboardStatistics getDashboardStatistics() {

        return dashboardStatistics.get();
    }

    /**
     * Returns the observable dashboard statistics property.
     *
     * @return the read-only statistics property
     */
    public ReadOnlyObjectProperty<DashboardStatistics>
    dashboardStatisticsProperty() {

        return dashboardStatistics.getReadOnlyProperty();
    }

    /**
     * Returns the last successful refresh time.
     *
     * @return the last refresh time
     */
    public LocalDateTime getLastRefresh() {

        return lastRefresh.get();
    }

    /**
     * Returns the observable last refresh property.
     *
     * @return the read-only refresh property
     */
    public ReadOnlyObjectProperty<LocalDateTime>
    lastRefreshProperty() {

        return lastRefresh.getReadOnlyProperty();
    }

    /**
     * Returns whether the initial data has been loaded.
     *
     * @return true if data has been loaded successfully
     */
    public boolean isLoaded() {

        return loaded.get();
    }

    /**
     * Returns the observable data loading property.
     *
     * @return the read-only loading property
     */
    public ReadOnlyBooleanProperty loadedProperty() {

        return loaded.getReadOnlyProperty();
    }

    /**
     * Returns the observable snapshot revision.
     *
     * @return the read-only revision property
     */
    public ReadOnlyLongProperty revisionProperty() {

        return revision.getReadOnlyProperty();
    }
}