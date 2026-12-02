package com.hotel.cli;

import com.hotel.exception.DatabaseException;
import com.hotel.exception.ValidationException;
import com.hotel.model.Guest;
import com.hotel.service.GuestService;

import java.util.Optional;

/**
 * Provides the command-line interface for guest management,
 * including CRUD operations, searching and reservation
 * history retrieval.
 */
public final class GuestMenu {

    private final GuestService guestService;
    private final ConsoleInput input;

    /**
     * Constructs the guest management menu.
     *
     * @param guestService the guest management service
     * @param input the shared console input handler
     */
    public GuestMenu(
            GuestService guestService,
            ConsoleInput input) {

        this.guestService = guestService;
        this.input = input;
    }

    /**
     * Displays the guest management menu and processes
     * user selections until the user returns.
     */
    public void show() {

        while (true) {

            ConsoleOutput.header("GUEST MANAGEMENT");

            System.out.println("""
                    1. Register guest
                    2. Display all guests
                    3. Display guest details
                    4. Update guest
                    5. Delete guest
                    6. Search guests

                    0. Back to main menu
                    """);

            try {

                int choice = input.readInt("Enter your choice");

                switch (choice) {

                    case 1 -> createGuest();
                    case 2 -> displayAllGuests();
                    case 3 -> displayGuestDetails();
                    case 4 -> updateGuest();
                    case 5 -> deleteGuest();
                    case 6 -> searchGuests();

                    case 0 -> {
                        return;
                    }

                    default -> ConsoleOutput.error(
                            "Invalid menu option.");
                }

            } catch (ValidationException | DatabaseException e) {

                ConsoleOutput.error(e.getMessage());
            }
        }
    }

    /**
     * Reads guest information and registers a new guest.
     */
    private void createGuest() {

        ConsoleOutput.header("REGISTER GUEST");

        Guest guest = readGuest(0);

        int guestId = guestService.create(guest);

        ConsoleOutput.success(
                "Guest registered successfully. ID: " + guestId);
    }

    /**
     * Displays all registered guests.
     */
    private void displayAllGuests() {

        ConsoleOutput.header("ALL GUESTS");

        ConsoleOutput.printList(
                guestService.findAll());
    }

    /**
     * Displays a guest's information and all reservations
     * associated with that guest.
     */
    private void displayGuestDetails() {

        ConsoleOutput.header("GUEST DETAILS");

        int guestId = input.readInt("Guest ID");

        Optional<Guest> result =
                guestService.findById(guestId);

        if (result.isEmpty()) {

            ConsoleOutput.info("Guest not found.");
            return;
        }

        ConsoleOutput.header("GUEST INFORMATION");

        ConsoleOutput.printRecord(result.get());

        ConsoleOutput.header("ASSOCIATED RESERVATIONS");

        ConsoleOutput.printList(
                guestService.getReservations(guestId));
    }

    /**
     * Reads updated information for an existing guest.
     */
    private void updateGuest() {

        ConsoleOutput.header("UPDATE GUEST");

        int guestId = input.readInt("Guest ID");

        Optional<Guest> result =
                guestService.findById(guestId);

        if (result.isEmpty()) {

            ConsoleOutput.info("Guest not found.");
            return;
        }

        ConsoleOutput.info("Current guest information:");

        ConsoleOutput.printRecord(result.get());

        Guest updated = readGuest(guestId);

        ConsoleOutput.printResult(
                guestService.update(updated),
                "Guest updated successfully.");
    }

    /**
     * Deletes an existing guest after user confirmation.
     */
    private void deleteGuest() {

        ConsoleOutput.header("DELETE GUEST");

        int guestId = input.readInt("Guest ID");

        if (input.confirm("Delete this guest?")) {

            ConsoleOutput.printResult(
                    guestService.delete(guestId),
                    "Guest deleted successfully.");

        } else {

            ConsoleOutput.info("Operation cancelled.");
        }
    }

    /**
     * Searches for guests using optional name
     * and identification number filters.
     */
    private void searchGuests() {

        ConsoleOutput.header("SEARCH GUESTS");

        String name = input.readString(
                "Guest name (Enter to skip)");

        String idNumber = input.readString(
                "ID number (Enter to skip)");

        ConsoleOutput.printList(
                guestService.search(name, idNumber));
    }

    /**
     * Reads guest attributes for creation or update.
     *
     * @param guestId the existing guest ID, or zero for creation
     * @return the guest containing the entered information
     */
    private Guest readGuest(int guestId) {

        String firstName = input.readString("First name");

        String lastName = input.readString("Last name");

        String email = input.readString(
                "Email (Enter to skip)");

        String phoneNumber = input.readString("Phone number");

        String idNumber = input.readString("ID number");

        return new Guest(
                guestId,
                firstName,
                lastName,
                email,
                phoneNumber,
                idNumber
        );
    }
}