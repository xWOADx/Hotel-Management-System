package com.hotel.cli;

import com.hotel.exception.DatabaseException;
import com.hotel.exception.ValidationException;
import com.hotel.model.Reservation;
import com.hotel.model.ReservationRoom;
import com.hotel.model.ReservationStatus;
import com.hotel.service.ReservationService;
import com.hotel.service.RoomService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Provides the command-line interface for reservation
 * management, including CRUD operations, searching,
 * cancellation and room assignment management.
 */
public final class ReservationMenu {

    private final ReservationService reservationService;
    private final RoomService roomService;
    private final ConsoleInput input;

    /**
     * Constructs the reservation management menu.
     *
     * @param reservationService the reservation service
     * @param roomService the room management service
     * @param input the shared console input handler
     */
    public ReservationMenu(
            ReservationService reservationService,
            RoomService roomService,
            ConsoleInput input) {

        this.reservationService = reservationService;
        this.roomService = roomService;
        this.input = input;
    }

    /**
     * Displays the reservation management menu and processes
     * user selections until the user returns.
     */
    public void show() {

        while (true) {

            ConsoleOutput.header("RESERVATION MANAGEMENT");

            System.out.println("""
                    1. Create reservation
                    2. Display all reservations
                    3. Display reservation details
                    4. Update reservation
                    5. Delete reservation
                    6. Search reservations
                    7. Cancel reservation
                    8. Manage assigned rooms

                    0. Back to main menu
                    """);

            try {

                int choice = input.readInt("Enter your choice");

                switch (choice) {

                    case 1 -> createReservation();
                    case 2 -> displayAllReservations();
                    case 3 -> displayReservationDetails();
                    case 4 -> updateReservation();
                    case 5 -> deleteReservation();
                    case 6 -> searchReservations();
                    case 7 -> cancelReservation();
                    case 8 -> manageAssignedRooms();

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
     * Reads reservation information, displays available rooms
     * and creates a reservation with its room assignments.
     */
    private void createReservation() {

        ConsoleOutput.header("CREATE RESERVATION");

        Reservation reservation = readReservation(null);

        displayAvailableRooms(reservation);

        int count = input.readInt("Number of rooms to assign");

        if (count < 1) {

            throw new ValidationException(
                    "A reservation must include at least one room.");
        }

        List<ReservationRoom> assignments = new ArrayList<>();

        for (int i = 0; i < count; i++) {

            ConsoleOutput.header("ROOM ASSIGNMENT " + (i + 1));

            assignments.add(readAssignment(0));
        }

        int reservationId = reservationService.create(
                reservation, assignments);

        ConsoleOutput.success(
                "Reservation created successfully. ID: "
                        + reservationId);
    }

    /**
     * Displays all registered reservations.
     */
    private void displayAllReservations() {

        ConsoleOutput.header("ALL RESERVATIONS");

        ConsoleOutput.printList(
                reservationService.findAll());
    }

    /**
     * Displays a reservation and all associated information,
     * including joined details and total accommodation cost.
     */
    private void displayReservationDetails() {

        ConsoleOutput.header("RESERVATION DETAILS");

        int reservationId =
                input.readInt("Reservation ID");

        Optional<Reservation> result =
                reservationService.findById(reservationId);

        if (result.isEmpty()) {

            ConsoleOutput.info("Reservation not found.");
            return;
        }

        Reservation reservation = result.get();

        ConsoleOutput.header("RESERVATION INFORMATION");

        ConsoleOutput.printRecord(reservation);

        ConsoleOutput.info(
                "Number of nights: "
                        + reservation.numberOfNights());

        ConsoleOutput.header("ASSOCIATED GUEST");

        ConsoleOutput.printOptional(
                reservationService.getGuest(reservationId));

        ConsoleOutput.header("ASSOCIATED HOTEL");

        ConsoleOutput.printOptional(
                reservationService.getHotel(reservationId));

        ConsoleOutput.header("ASSIGNED ROOMS");

        ConsoleOutput.printList(
                reservationService.getRooms(reservationId));

        ConsoleOutput.header("ROOM ASSIGNMENTS");

        ConsoleOutput.printList(
                reservationService.getRoomAssignments(
                        reservationId));

        ConsoleOutput.header("PAYMENT INFORMATION");

        Optional<?> payment =
                reservationService.getPayment(reservationId);

        if (payment.isPresent()) {

            ConsoleOutput.printRecord(payment.get());

        } else {

            ConsoleOutput.info("No payment recorded.");
        }

        ConsoleOutput.header("JOINED RESERVATION DETAILS");

        ConsoleOutput.printList(
                reservationService.getDetails(reservationId));

        ConsoleOutput.header("TOTAL ACCOMMODATION COST");

        BigDecimal totalCost =
                reservationService.calculateTotalCost(
                        reservationId);

        ConsoleOutput.info(
                "Total cost: " + totalCost.toPlainString());
    }

    /**
     * Reads updated information for an existing reservation.
     */
    private void updateReservation() {

        ConsoleOutput.header("UPDATE RESERVATION");

        int reservationId =
                input.readInt("Reservation ID");

        Optional<Reservation> result =
                reservationService.findById(reservationId);

        if (result.isEmpty()) {

            ConsoleOutput.info("Reservation not found.");
            return;
        }

        Reservation existing = result.get();

        ConsoleOutput.info("Current reservation information:");

        ConsoleOutput.printRecord(existing);

        Reservation updated = readReservation(existing);

        ConsoleOutput.printResult(
                reservationService.update(updated),
                "Reservation updated successfully.");
    }

    /**
     * Deletes a reservation after user confirmation.
     */
    private void deleteReservation() {

        ConsoleOutput.header("DELETE RESERVATION");

        int reservationId =
                input.readInt("Reservation ID");

        if (input.confirm("Delete this reservation?")) {

            ConsoleOutput.printResult(
                    reservationService.delete(reservationId),
                    "Reservation deleted successfully.");

        } else {

            ConsoleOutput.info("Operation cancelled.");
        }
    }

    /**
     * Searches for reservations using optional hotel,
     * guest, status and date filters.
     */
    private void searchReservations() {

        ConsoleOutput.header("SEARCH RESERVATIONS");

        Integer hotelId =
                input.readOptionalInt("Hotel ID");

        Integer guestId =
                input.readOptionalInt("Guest ID");

        ReservationStatus status =
                input.readOptionalEnum(
                        "Reservation status",
                        ReservationStatus.class);

        LocalDate fromDate =
                input.readOptionalDate("From date");

        LocalDate toDate =
                input.readOptionalDate("To date");

        ConsoleOutput.printList(
                reservationService.search(
                        hotelId,
                        guestId,
                        status,
                        fromDate,
                        toDate
                )
        );
    }

    /**
     * Cancels an existing reservation after confirmation.
     */
    private void cancelReservation() {

        ConsoleOutput.header("CANCEL RESERVATION");

        int reservationId =
                input.readInt("Reservation ID");

        if (input.confirm("Cancel this reservation?")) {

            ConsoleOutput.printResult(
                    reservationService.cancel(reservationId),
                    "Reservation cancelled successfully.");

        } else {

            ConsoleOutput.info("Operation cancelled.");
        }
    }

    /**
     * Displays the room assignment management submenu
     * for a selected reservation.
     */
    private void manageAssignedRooms() {

        int reservationId =
                input.readInt("Reservation ID");

        if (reservationService
                .findById(reservationId).isEmpty()) {

            ConsoleOutput.info("Reservation not found.");
            return;
        }

        while (true) {

            ConsoleOutput.header(
                    "ROOM ASSIGNMENTS - RESERVATION "
                            + reservationId);

            System.out.println("""
                    1. Display assigned rooms
                    2. Add room assignment
                    3. Update nightly rate
                    4. Remove room assignment

                    0. Back to reservation menu
                    """);

            try {

                int choice = input.readInt("Enter your choice");

                switch (choice) {

                    case 1 -> displayAssignedRooms(reservationId);
                    case 2 -> addRoom(reservationId);
                    case 3 -> updateRoom(reservationId);
                    case 4 -> removeRoom(reservationId);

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
     * Displays assigned rooms and their association records.
     *
     * @param reservationId the reservation ID
     */
    private void displayAssignedRooms(int reservationId) {

        ConsoleOutput.header("ASSIGNED ROOMS");

        ConsoleOutput.printList(
                reservationService.getRooms(reservationId));

        ConsoleOutput.header("ROOM ASSIGNMENT RECORDS");

        ConsoleOutput.printList(
                reservationService.getRoomAssignments(
                        reservationId));
    }

    /**
     * Displays available rooms and adds a new room assignment.
     *
     * @param reservationId the reservation ID
     */
    private void addRoom(int reservationId) {

        Reservation reservation =
                reservationService.findById(reservationId)
                        .orElseThrow(() ->
                                new ValidationException(
                                        "Reservation does not exist."));

        displayAvailableRooms(reservation);

        ReservationRoom assignment =
                readAssignment(reservationId);

        ConsoleOutput.printResult(
                reservationService.addRoom(assignment),
                "Room assigned successfully.");
    }

    /**
     * Updates the nightly rate of an existing room assignment.
     *
     * @param reservationId the reservation ID
     */
    private void updateRoom(int reservationId) {

        displayAssignedRooms(reservationId);

        int roomId = input.readInt("Room ID");

        BigDecimal nightlyRate =
                input.readDecimal("New nightly rate");

        ReservationRoom updated = new ReservationRoom(
                reservationId,
                roomId,
                nightlyRate
        );

        ConsoleOutput.printResult(
                reservationService.updateRoom(updated),
                "Nightly rate updated successfully.");
    }

    /**
     * Removes a room assignment after user confirmation.
     *
     * @param reservationId the reservation ID
     */
    private void removeRoom(int reservationId) {

        displayAssignedRooms(reservationId);

        int roomId =
                input.readInt("Room ID to remove");

        if (input.confirm("Remove this room assignment?")) {

            ConsoleOutput.printResult(
                    reservationService.removeRoom(
                            reservationId, roomId),
                    "Room assignment removed successfully.");

        } else {

            ConsoleOutput.info("Operation cancelled.");
        }
    }

    /**
     * Displays available rooms for a reservation's hotel
     * and requested stay period.
     *
     * @param reservation the reservation information
     */
    private void displayAvailableRooms(
            Reservation reservation) {

        ConsoleOutput.header("AVAILABLE ROOMS");

        ConsoleOutput.printList(
                roomService.findAvailableRooms(
                        reservation.hotelId(),
                        reservation.checkInDate(),
                        reservation.checkOutDate()
                )
        );
    }

    /**
     * Reads reservation attributes for creation or update.
     * Preserves the hotel and creation date during updates.
     *
     * @param existing the existing reservation, or null
     *                 when creating a new reservation
     * @return the reservation containing the entered information
     */
    private Reservation readReservation(
            Reservation existing) {

        int reservationId =
                existing == null ? 0 : existing.reservationId();

        int hotelId;

        if (existing == null) {

            hotelId = input.readInt("Hotel ID");

        } else {

            hotelId = existing.hotelId();

            ConsoleOutput.info("Hotel ID: " + hotelId);
        }

        int guestId = input.readInt("Guest ID");

        LocalDate checkInDate =
                input.readDate("Check-in date");

        LocalDate checkOutDate =
                input.readDate("Check-out date");

        int numOfAdults =
                input.readInt("Number of adults");

        int numOfChildren =
                input.readInt("Number of children");

        ReservationStatus status;

        if (existing == null) {

            status = ReservationStatus.CONFIRMED;

        } else {

            status = input.readEnum(
                    "Reservation status",
                    ReservationStatus.class);
        }

        LocalDateTime reservationDate =
                existing == null
                        ? null
                        : existing.reservationDate();

        return new Reservation(
                reservationId,
                guestId,
                checkInDate,
                checkOutDate,
                status,
                hotelId,
                reservationDate,
                numOfAdults,
                numOfChildren
        );
    }

    /**
     * Reads the room ID and nightly rate of an assignment.
     *
     * @param reservationId the reservation ID, or zero
     *                      for a new reservation
     * @return the room assignment containing the entered values
     */
    private ReservationRoom readAssignment(
            int reservationId) {

        int roomId = input.readInt("Room ID");

        BigDecimal nightlyRate =
                input.readDecimal("Nightly rate");

        return new ReservationRoom(
                reservationId,
                roomId,
                nightlyRate
        );
    }
}