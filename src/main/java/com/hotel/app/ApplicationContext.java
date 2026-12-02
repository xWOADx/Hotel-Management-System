package com.hotel.app;

import com.hotel.repository.*;
import com.hotel.service.*;
import com.hotel.repository.StatisticsRepository;
import com.hotel.service.StatisticsService;
import com.hotel.service.SettingsService;

/**
 * Initializes and provides the repositories and services
 * required by the Hotel Management System.
 *
 * The context is shared by the presentation components
 * within each application instance.
 */
public final class ApplicationContext {
    private final SettingsService settingsService;
    private final StatisticsService statisticsService;
    private final HotelService hotelService;
    private final RoomTypeService roomTypeService;
    private final RoomService roomService;
    private final GuestService guestService;
    private final ReservationService reservationService;
    private final PaymentService paymentService;
    private final EmployeeService employeeService;

    /**
     * Initializes all repositories and injects them
     * into their corresponding services.
     */
    public ApplicationContext() {

        // Repository initialization
        StatisticsRepository statisticsRepository =
                new StatisticsRepository();

        this.settingsService = new SettingsService();

        this.statisticsService =
                new StatisticsService(statisticsRepository);

        HotelRepository hotelRepository =
                new HotelRepository();

        HotelPhoneRepository hotelPhoneRepository =
                new HotelPhoneRepository();

        RoomTypeRepository roomTypeRepository =
                new RoomTypeRepository();

        RoomRepository roomRepository =
                new RoomRepository();

        GuestRepository guestRepository =
                new GuestRepository();

        ReservationRepository reservationRepository =
                new ReservationRepository();

        ReservationRoomRepository reservationRoomRepository =
                new ReservationRoomRepository();

        PaymentRepository paymentRepository =
                new PaymentRepository();

        EmployeeRepository employeeRepository =
                new EmployeeRepository();

        // Service initialization

        hotelService = new HotelService(
                hotelRepository,
                hotelPhoneRepository,
                roomRepository,
                roomTypeRepository,
                employeeRepository,
                reservationRepository
        );

        roomTypeService = new RoomTypeService(
                roomTypeRepository,
                hotelRepository,
                roomRepository
        );

        roomService = new RoomService(
                roomRepository,
                hotelRepository,
                roomTypeRepository,
                reservationRepository,
                reservationRoomRepository
        );

        guestService = new GuestService(
                guestRepository,
                reservationRepository
        );

        reservationService = new ReservationService(
                reservationRepository,
                reservationRoomRepository,
                roomRepository,
                hotelRepository,
                guestRepository,
                paymentRepository,
                roomTypeRepository
        );

        paymentService = new PaymentService(
                paymentRepository,
                reservationRepository
        );

        employeeService = new EmployeeService(
                employeeRepository,
                hotelRepository
        );
    }

    /**
     * Returns the hotel management service.
     *
     * @return the hotel service
     */
    public HotelService getHotelService() {
        return hotelService;
    }

    /**
     * Returns the room type management service.
     *
     * @return the room type service
     */
    public RoomTypeService getRoomTypeService() {
        return roomTypeService;
    }

    /**
     * Returns the room management service.
     *
     * @return the room service
     */
    public RoomService getRoomService() {
        return roomService;
    }

    /**
     * Returns the guest management service.
     *
     * @return the guest service
     */
    public GuestService getGuestService() {
        return guestService;
    }

    /**
     * Returns the application settings service.
     *
     * @return the settings service
     */
    public SettingsService getSettingsService() {

        return settingsService;
    }

    /**
     * Returns the statistics service.
     *
     * @return the statistics service
     */
    public StatisticsService getStatisticsService() {

        return statisticsService;
    }

    /**
     * Returns the reservation management service.
     *
     * @return the reservation service
     */
    public ReservationService getReservationService() {
        return reservationService;
    }

    /**
     * Returns the payment management service.
     *
     * @return the payment service
     */
    public PaymentService getPaymentService() {
        return paymentService;
    }

    /**
     * Returns the employee management service.
     *
     * @return the employee service
     */
    public EmployeeService getEmployeeService() {
        return employeeService;
    }
}