package com.hotel.cli;

import com.hotel.exception.DatabaseException;
import com.hotel.exception.ValidationException;
import com.hotel.model.RoomType;
import com.hotel.service.RoomTypeService;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Provides the command-line interface for room type
 * management, including CRUD operations, searching
 * and relationship retrieval.
 */
public final class RoomTypeMenu {

    private final RoomTypeService roomTypeService;
    private final ConsoleInput input;

    /**
     * Constructs the room type management menu.
     *
     * @param roomTypeService the room type management service
     * @param input the shared console input handler
     */
    public RoomTypeMenu(
            RoomTypeService roomTypeService,
            ConsoleInput input) {

        this.roomTypeService = roomTypeService;
        this.input = input;
    }

    /**
     * Displays the room type management menu and
     * processes user selections until the user returns.
     */
    public void show() {

        while (true) {

            ConsoleOutput.header("ROOM TYPE MANAGEMENT");

            System.out.println("""
                    1. Add room type
                    2. Display all room types
                    3. Display room type details
                    4. Update room type
                    5. Delete room type
                    6. Search room types

                    0. Back to main menu
                    """);

            try {

                int choice = input.readInt("Enter your choice");

                switch (choice) {

                    case 1 -> createRoomType();
                    case 2 -> displayAllRoomTypes();
                    case 3 -> displayRoomTypeDetails();
                    case 4 -> updateRoomType();
                    case 5 -> deleteRoomType();
                    case 6 -> searchRoomTypes();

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
     * Reads room type information and creates
     * a new room type.
     */
    private void createRoomType() {

        ConsoleOutput.header("ADD ROOM TYPE");

        RoomType roomType = readRoomType(0);

        int roomTypeId =
                roomTypeService.create(roomType);

        ConsoleOutput.success(
                "Room type created successfully. ID: "
                        + roomTypeId);
    }

    /**
     * Displays all registered room types.
     */
    private void displayAllRoomTypes() {

        ConsoleOutput.header("ALL ROOM TYPES");

        ConsoleOutput.printList(
                roomTypeService.findAll());
    }

    /**
     * Displays a room type, its associated hotel
     * and all rooms belonging to it.
     */
    private void displayRoomTypeDetails() {

        ConsoleOutput.header("ROOM TYPE DETAILS");

        int roomTypeId = input.readInt("Room type ID");

        Optional<RoomType> result =
                roomTypeService.findById(roomTypeId);

        if (result.isEmpty()) {

            ConsoleOutput.info("Room type not found.");
            return;
        }

        ConsoleOutput.header("ROOM TYPE INFORMATION");

        ConsoleOutput.printRecord(result.get());

        ConsoleOutput.header("ASSOCIATED HOTEL");

        ConsoleOutput.printOptional(
                roomTypeService.getHotel(roomTypeId));

        ConsoleOutput.header("ASSOCIATED ROOMS");

        ConsoleOutput.printList(
                roomTypeService.getRooms(roomTypeId));
    }

    /**
     * Reads updated information for an existing room type.
     */
    private void updateRoomType() {

        ConsoleOutput.header("UPDATE ROOM TYPE");

        int roomTypeId = input.readInt("Room type ID");

        Optional<RoomType> result =
                roomTypeService.findById(roomTypeId);

        if (result.isEmpty()) {

            ConsoleOutput.info("Room type not found.");
            return;
        }

        ConsoleOutput.info("Current room type information:");

        ConsoleOutput.printRecord(result.get());

        RoomType updated = readRoomType(roomTypeId);

        ConsoleOutput.printResult(
                roomTypeService.update(updated),
                "Room type updated successfully.");
    }

    /**
     * Deletes an existing room type after confirmation.
     */
    private void deleteRoomType() {

        ConsoleOutput.header("DELETE ROOM TYPE");

        int roomTypeId = input.readInt("Room type ID");

        if (input.confirm("Delete this room type?")) {

            ConsoleOutput.printResult(
                    roomTypeService.delete(roomTypeId),
                    "Room type deleted successfully.");

        } else {

            ConsoleOutput.info("Operation cancelled.");
        }
    }

    /**
     * Searches for room types using optional
     * hotel ID and type name filters.
     */
    private void searchRoomTypes() {

        ConsoleOutput.header("SEARCH ROOM TYPES");

        Integer hotelId =
                input.readOptionalInt("Hotel ID");

        String typeName = input.readString(
                "Type name (Enter to skip)");

        ConsoleOutput.printList(
                roomTypeService.search(hotelId, typeName));
    }

    /**
     * Reads room type attributes for creation or update.
     *
     * @param roomTypeId the existing room type ID,
     *                   or zero for creation
     * @return the room type containing the entered information
     */
    private RoomType readRoomType(int roomTypeId) {

        int hotelId = input.readInt("Hotel ID");

        String typeName = input.readString("Type name");

        String description = input.readString(
                "Description (Enter to skip)");

        int maxOccupancy =
                input.readInt("Maximum occupancy");

        BigDecimal basePrice =
                input.readDecimal("Base price");

        return new RoomType(
                roomTypeId,
                hotelId,
                typeName,
                description,
                maxOccupancy,
                basePrice
        );
    }
}