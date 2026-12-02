package com.hotel.cli;

import com.hotel.exception.DatabaseException;
import com.hotel.exception.ValidationException;
import com.hotel.model.OperationalStatus;
import com.hotel.model.Room;
import com.hotel.service.RoomService;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Provides the command-line interface for room management,
 * including CRUD operations, searching, availability
 * and relationship retrieval.
 */
public final class RoomMenu {

    private final RoomService roomService;
    private final ConsoleInput input;

    /**
     * Constructs the room management menu.
     *
     * @param roomService the room management service
     * @param input the shared console input handler
     */
    public RoomMenu(
            RoomService roomService,
            ConsoleInput input) {

        this.roomService = roomService;
        this.input = input;
    }

    /**
     * Displays the room management menu and processes
     * user selections until the user returns.
     */
    public void show() {

        while (true) {

            ConsoleOutput.header("ROOM MANAGEMENT");

            System.out.println("""
                    1. Add room
                    2. Display all rooms
                    3. Display room details
                    4. Update room
                    5. Delete room
                    6. Search rooms
                    7. Find available rooms

                    0. Back to main menu
                    """);

            try {

                int choice = input.readInt("Enter your choice");

                switch (choice) {

                    case 1 -> createRoom();
                    case 2 -> displayAllRooms();
                    case 3 -> displayRoomDetails();
                    case 4 -> updateRoom();
                    case 5 -> deleteRoom();
                    case 6 -> searchRooms();
                    case 7 -> findAvailableRooms();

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
     * Reads room information and creates a new room.
     */
    private void createRoom() {

        ConsoleOutput.header("ADD ROOM");

        Room room = readRoom(0);

        int roomId = roomService.create(room);

        ConsoleOutput.success(
                "Room created successfully. ID: " + roomId);
    }

    /**
     * Displays all registered rooms.
     */
    private void displayAllRooms() {

        ConsoleOutput.header("ALL ROOMS");

        ConsoleOutput.printList(
                roomService.findAll());
    }

    /**
     * Displays a room's information, associated hotel,
     * room type, reservations and assignment records.
     */
    private void displayRoomDetails() {

        ConsoleOutput.header("ROOM DETAILS");

        int roomId = input.readInt("Room ID");

        Optional<Room> result =
                roomService.findById(roomId);

        if (result.isEmpty()) {

            ConsoleOutput.info("Room not found.");
            return;
        }

        ConsoleOutput.header("ROOM INFORMATION");

        ConsoleOutput.printRecord(result.get());

        ConsoleOutput.header("ASSOCIATED HOTEL");

        ConsoleOutput.printOptional(
                roomService.getHotel(roomId));

        ConsoleOutput.header("ASSOCIATED ROOM TYPE");

        ConsoleOutput.printOptional(
                roomService.getRoomType(roomId));

        ConsoleOutput.header("RESERVATIONS");

        ConsoleOutput.printList(
                roomService.getReservations(roomId));

        ConsoleOutput.header("RESERVATION ASSIGNMENTS");

        ConsoleOutput.printList(
                roomService.getReservationAssignments(roomId));
    }

    /**
     * Reads updated information for an existing room.
     */
    private void updateRoom() {

        ConsoleOutput.header("UPDATE ROOM");

        int roomId = input.readInt("Room ID");

        Optional<Room> result =
                roomService.findById(roomId);

        if (result.isEmpty()) {

            ConsoleOutput.info("Room not found.");
            return;
        }

        ConsoleOutput.info("Current room information:");

        ConsoleOutput.printRecord(result.get());

        Room updated = readRoom(roomId);

        ConsoleOutput.printResult(
                roomService.update(updated),
                "Room updated successfully.");
    }

    /**
     * Deletes an existing room after user confirmation.
     */
    private void deleteRoom() {

        ConsoleOutput.header("DELETE ROOM");

        int roomId = input.readInt("Room ID");

        if (input.confirm("Delete this room?")) {

            ConsoleOutput.printResult(
                    roomService.delete(roomId),
                    "Room deleted successfully.");

        } else {

            ConsoleOutput.info("Operation cancelled.");
        }
    }

    /**
     * Searches for rooms using optional hotel ID,
     * room number, room type and operational status filters.
     */
    private void searchRooms() {

        ConsoleOutput.header("SEARCH ROOMS");

        Integer hotelId =
                input.readOptionalInt("Hotel ID");

        String roomNumber = input.readString(
                "Room number (Enter to skip)");

        Integer roomTypeId =
                input.readOptionalInt("Room type ID");

        OperationalStatus status =
                input.readOptionalEnum(
                        "Operational status",
                        OperationalStatus.class);

        ConsoleOutput.printList(
                roomService.search(
                        hotelId,
                        roomNumber,
                        roomTypeId,
                        status
                )
        );
    }

    /**
     * Retrieves available operational rooms in a hotel
     * during the requested reservation period.
     */
    private void findAvailableRooms() {

        ConsoleOutput.header("FIND AVAILABLE ROOMS");

        int hotelId = input.readInt("Hotel ID");

        LocalDate checkInDate =
                input.readDate("Check-in date");

        LocalDate checkOutDate =
                input.readDate("Check-out date");

        ConsoleOutput.header("AVAILABLE ROOMS");

        ConsoleOutput.printList(
                roomService.findAvailableRooms(
                        hotelId,
                        checkInDate,
                        checkOutDate
                )
        );
    }

    /**
     * Reads room attributes for creation or update.
     *
     * @param roomId the existing room ID, or zero for creation
     * @return the room containing the entered information
     */
    private Room readRoom(int roomId) {

        int hotelId = input.readInt("Hotel ID");

        String roomNumber = input.readString("Room number");

        int floor = input.readInt("Floor");

        int roomTypeId = input.readInt("Room type ID");

        OperationalStatus status = input.readEnum(
                "Operational status",
                OperationalStatus.class);

        return new Room(
                roomId,
                hotelId,
                roomNumber,
                floor,
                roomTypeId,
                status
        );
    }
}