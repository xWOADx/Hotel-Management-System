package com.hotel.cli;

import com.hotel.exception.DatabaseException;
import com.hotel.exception.ValidationException;
import com.hotel.model.Hotel;
import com.hotel.service.HotelService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Provides the command-line interface for hotel management,
 * including CRUD operations, relationship retrieval
 * and phone number management.
 */
public final class HotelMenu {

    private final HotelService hotelService;
    private final ConsoleInput input;

    /**
     * Constructs the hotel management menu.
     *
     * @param hotelService the hotel management service
     * @param input the shared console input handler
     */
    public HotelMenu(
            HotelService hotelService,
            ConsoleInput input) {

        this.hotelService = hotelService;
        this.input = input;
    }

    /**
     * Displays the hotel management menu and processes
     * user selections until the user returns.
     */
    public void show() {

        while (true) {

            ConsoleOutput.header("HOTEL MANAGEMENT");

            System.out.println("""
                    1. Add hotel
                    2. Display all hotels
                    3. Display hotel details
                    4. Update hotel
                    5. Delete hotel
                    6. Search hotels
                    7. Manage phone numbers

                    0. Back to main menu
                    """);

            try {

                int choice = input.readInt("Enter your choice");

                switch (choice) {

                    case 1 -> createHotel();
                    case 2 -> displayAllHotels();
                    case 3 -> displayHotelDetails();
                    case 4 -> updateHotel();
                    case 5 -> deleteHotel();
                    case 6 -> searchHotels();
                    case 7 -> managePhoneNumbers();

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
     * Reads hotel information and phone numbers,
     * then creates a new hotel.
     */
    private void createHotel() {

        ConsoleOutput.header("ADD HOTEL");

        Hotel hotel = readHotel(0);

        int count = input.readInt("Number of phone numbers");

        if (count < 1) {

            throw new ValidationException(
                    "A hotel must have at least one phone number.");
        }

        List<String> phoneNumbers = new ArrayList<>();

        for (int i = 0; i < count; i++) {

            phoneNumbers.add(
                    input.readString("Phone number " + (i + 1)));
        }

        int hotelId = hotelService.create(
                hotel, phoneNumbers);

        ConsoleOutput.success(
                "Hotel created successfully. ID: " + hotelId);
    }

    /**
     * Displays all registered hotels.
     */
    private void displayAllHotels() {

        ConsoleOutput.header("ALL HOTELS");

        ConsoleOutput.printList(
                hotelService.findAll());
    }

    /**
     * Displays a hotel's information and all records
     * associated with it.
     */
    private void displayHotelDetails() {

        ConsoleOutput.header("HOTEL DETAILS");

        int hotelId = input.readInt("Hotel ID");

        Optional<Hotel> result =
                hotelService.findById(hotelId);

        if (result.isEmpty()) {

            ConsoleOutput.info("Hotel not found.");
            return;
        }

        ConsoleOutput.header("HOTEL INFORMATION");

        ConsoleOutput.printRecord(result.get());

        ConsoleOutput.header("PHONE NUMBERS");

        ConsoleOutput.printList(
                hotelService.getPhoneNumbers(hotelId));

        ConsoleOutput.header("ROOM TYPES");

        ConsoleOutput.printList(
                hotelService.getRoomTypes(hotelId));

        ConsoleOutput.header("ROOMS");

        ConsoleOutput.printList(
                hotelService.getRooms(hotelId));

        ConsoleOutput.header("EMPLOYEES");

        ConsoleOutput.printList(
                hotelService.getEmployees(hotelId));

        ConsoleOutput.header("RESERVATIONS");

        ConsoleOutput.printList(
                hotelService.getReservations(hotelId));
    }

    /**
     * Reads updated information for an existing hotel.
     */
    private void updateHotel() {

        ConsoleOutput.header("UPDATE HOTEL");

        int hotelId = input.readInt("Hotel ID");

        Optional<Hotel> result =
                hotelService.findById(hotelId);

        if (result.isEmpty()) {

            ConsoleOutput.info("Hotel not found.");
            return;
        }

        ConsoleOutput.info("Current hotel information:");

        ConsoleOutput.printRecord(result.get());

        Hotel updated = readHotel(hotelId);

        ConsoleOutput.printResult(
                hotelService.update(updated),
                "Hotel updated successfully.");
    }

    /**
     * Deletes an existing hotel after user confirmation.
     */
    private void deleteHotel() {

        ConsoleOutput.header("DELETE HOTEL");

        int hotelId = input.readInt("Hotel ID");

        if (input.confirm("Delete this hotel?")) {

            ConsoleOutput.printResult(
                    hotelService.delete(hotelId),
                    "Hotel deleted successfully.");

        } else {

            ConsoleOutput.info("Operation cancelled.");
        }
    }

    /**
     * Searches for hotels by name and city.
     */
    private void searchHotels() {

        ConsoleOutput.header("SEARCH HOTELS");

        String name = input.readString(
                "Hotel name (Enter to skip)");

        String city = input.readString(
                "City (Enter to skip)");

        ConsoleOutput.printList(
                hotelService.search(name, city));
    }

    /**
     * Displays the phone number management submenu
     * for a selected hotel.
     */
    private void managePhoneNumbers() {

        int hotelId = input.readInt("Hotel ID");

        if (hotelService.findById(hotelId).isEmpty()) {

            ConsoleOutput.info("Hotel not found.");
            return;
        }

        while (true) {

            ConsoleOutput.header(
                    "PHONE NUMBER MANAGEMENT - HOTEL " + hotelId);

            System.out.println("""
                    1. Display phone numbers
                    2. Add phone number
                    3. Update phone number
                    4. Delete phone number

                    0. Back to hotel menu
                    """);

            try {

                int choice = input.readInt("Enter your choice");

                switch (choice) {

                    case 1 -> displayPhoneNumbers(hotelId);
                    case 2 -> addPhoneNumber(hotelId);
                    case 3 -> updatePhoneNumber(hotelId);
                    case 4 -> deletePhoneNumber(hotelId);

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
     * Displays all phone numbers belonging to a hotel.
     *
     * @param hotelId the hotel ID
     */
    private void displayPhoneNumbers(int hotelId) {

        ConsoleOutput.header("HOTEL PHONE NUMBERS");

        ConsoleOutput.printList(
                hotelService.getPhoneNumbers(hotelId));
    }

    /**
     * Adds a phone number to an existing hotel.
     *
     * @param hotelId the hotel ID
     */
    private void addPhoneNumber(int hotelId) {

        String phoneNumber = input.readString("Phone number");

        ConsoleOutput.printResult(
                hotelService.addPhoneNumber(
                        hotelId, phoneNumber),
                "Phone number added successfully.");
    }

    /**
     * Updates an existing hotel phone number.
     *
     * @param hotelId the hotel ID
     */
    private void updatePhoneNumber(int hotelId) {

        displayPhoneNumbers(hotelId);

        String oldPhoneNumber =
                input.readString("Current phone number");

        String newPhoneNumber =
                input.readString("New phone number");

        ConsoleOutput.printResult(
                hotelService.updatePhoneNumber(
                        hotelId,
                        oldPhoneNumber,
                        newPhoneNumber),
                "Phone number updated successfully.");
    }

    /**
     * Deletes a hotel phone number after confirmation.
     *
     * @param hotelId the hotel ID
     */
    private void deletePhoneNumber(int hotelId) {

        displayPhoneNumbers(hotelId);

        String phoneNumber =
                input.readString("Phone number to delete");

        if (input.confirm("Delete this phone number?")) {

            ConsoleOutput.printResult(
                    hotelService.deletePhoneNumber(
                            hotelId, phoneNumber),
                    "Phone number deleted successfully.");

        } else {

            ConsoleOutput.info("Operation cancelled.");
        }
    }

    /**
     * Reads hotel attributes for creation or update.
     *
     * @param hotelId the existing hotel ID, or zero for creation
     * @return the hotel record containing the entered information
     */
    private Hotel readHotel(int hotelId) {

        String name = input.readString("Hotel name");

        String country = input.readString("Country");

        String region = input.readString("Region");

        String city = input.readString("City");

        String street = input.readString("Street");

        Integer starRating = input.readOptionalInt(
                "Star rating (1-5)");

        return new Hotel(
                hotelId,
                name,
                country,
                region,
                city,
                street,
                starRating
        );
    }
}