package com.hotel.cli;

import com.hotel.app.ApplicationContext;
import com.hotel.exception.ValidationException;

/**
 * Provides the main navigation menu for the
 * command-line hotel management application.
 */
public final class MainMenu {

    private final ConsoleInput input;

    private final HotelMenu hotelMenu;
    private final RoomTypeMenu roomTypeMenu;
    private final RoomMenu roomMenu;
    private final GuestMenu guestMenu;
    private final ReservationMenu reservationMenu;
    private final PaymentMenu paymentMenu;
    private final EmployeeMenu employeeMenu;

    /**
     * Constructs the main menu and initializes all
     * entity-specific menus using the application context.
     *
     * @param context the initialized application context
     * @param input the shared console input handler
     */
    public MainMenu(
            ApplicationContext context,
            ConsoleInput input) {

        this.input = input;

        this.hotelMenu = new HotelMenu(
                context.getHotelService(),
                input);

        this.roomTypeMenu = new RoomTypeMenu(
                context.getRoomTypeService(),
                input);

        this.roomMenu = new RoomMenu(
                context.getRoomService(),
                input);

        this.guestMenu = new GuestMenu(
                context.getGuestService(),
                input);

        this.reservationMenu = new ReservationMenu(
                context.getReservationService(),
                context.getRoomService(),
                input);

        this.paymentMenu = new PaymentMenu(
                context.getPaymentService(),
                input);

        this.employeeMenu = new EmployeeMenu(
                context.getEmployeeService(),
                input);
    }

    /**
     * Displays the main menu and processes user
     * selections until the application is closed.
     */
    public void show() {

        while (true) {

            ConsoleOutput.header(
                    "HOTEL MANAGEMENT SYSTEM");

            System.out.println("""
                    1. Hotel Management
                    2. Room Type Management
                    3. Room Management
                    4. Guest Management
                    5. Reservation Management
                    6. Payment Management
                    7. Employee Management

                    0. Exit
                    """);

            try {

                int choice = input.readInt(
                        "Enter your choice");

                switch (choice) {

                    case 1 -> hotelMenu.show();
                    case 2 -> roomTypeMenu.show();
                    case 3 -> roomMenu.show();
                    case 4 -> guestMenu.show();
                    case 5 -> reservationMenu.show();
                    case 6 -> paymentMenu.show();
                    case 7 -> employeeMenu.show();

                    case 0 -> {

                        ConsoleOutput.info(
                                "Application closed. Goodbye!");

                        return;
                    }

                    default -> ConsoleOutput.error(
                            "Invalid menu option.");
                }

            } catch (ValidationException e) {

                ConsoleOutput.error(e.getMessage());
            }
        }
    }
}