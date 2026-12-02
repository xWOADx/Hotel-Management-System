package com.hotel.service;

import com.hotel.dto.ReservationDetails;
import com.hotel.exception.ValidationException;
import com.hotel.model.*;
import com.hotel.repository.*;
import com.hotel.util.ValidationUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Provides reservation management services, including
 * room assignment, availability validation, occupancy
 * validation, status management and relationship retrieval.
 */
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationRoomRepository reservationRoomRepository;
    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final GuestRepository guestRepository;
    private final PaymentRepository paymentRepository;
    private final RoomTypeRepository roomTypeRepository;

    /**
     * Constructs the reservation service with its required repositories.
     *
     * @param reservationRepository the reservation repository
     * @param reservationRoomRepository the association repository
     * @param roomRepository the room repository
     * @param hotelRepository the hotel repository
     * @param guestRepository the guest repository
     * @param paymentRepository the payment repository
     * @param roomTypeRepository the room type repository
     */
    public ReservationService(
            ReservationRepository reservationRepository,
            ReservationRoomRepository reservationRoomRepository,
            RoomRepository roomRepository,
            HotelRepository hotelRepository,
            GuestRepository guestRepository,
            PaymentRepository paymentRepository,
            RoomTypeRepository roomTypeRepository) {

        this.reservationRepository = reservationRepository;
        this.reservationRoomRepository = reservationRoomRepository;
        this.roomRepository = roomRepository;
        this.hotelRepository = hotelRepository;
        this.guestRepository = guestRepository;
        this.paymentRepository = paymentRepository;
        this.roomTypeRepository = roomTypeRepository;
    }

    /**
     * Creates a reservation with at least one assigned room.
     *
     * @param reservation the reservation to create
     * @param assignments the requested rooms and nightly rates
     * @return the generated reservation ID
     * @throws ValidationException if the reservation or
     *         its room assignments are invalid
     */
    public int create(
            Reservation reservation,
            List<ReservationRoom> assignments) {

        validateReservation(reservation);
        validateRelationships(reservation);

        if (reservation.status() != ReservationStatus.CONFIRMED) {

            throw new ValidationException(
                    "New reservations must be confirmed.");
        }

        ValidationUtils.requireNonNull(
                assignments, "Room assignments");

        if (assignments.isEmpty()) {

            throw new ValidationException(
                    "A reservation must include at least one room.");
        }

        Set<Integer> uniqueRooms = new HashSet<>();

        for (ReservationRoom assignment : assignments) {

            ValidationUtils.requireNonNull(
                    assignment, "Room assignment");

            if (!uniqueRooms.add(assignment.roomId())) {

                throw new ValidationException(
                        "Duplicate room assignment.");
            }

            validateAssignment(
                    reservation, assignment, 0);
        }

        validateOccupancy(reservation, assignments);

        int reservationId =
                reservationRepository.insert(reservation);

        for (ReservationRoom assignment : assignments) {

            boolean inserted = reservationRoomRepository.insert(
                    new ReservationRoom(
                            reservationId,
                            assignment.roomId(),
                            assignment.nightlyRate()
                    )
            );

            if (!inserted) {

                throw new ValidationException(
                        "Failed to assign room "
                                + assignment.roomId()
                                + " to reservation "
                                + reservationId + ".");
            }
        }

        return reservationId;
    }

    /**
     * Retrieves a reservation by its unique ID.
     *
     * @param reservationId the reservation ID
     * @return an Optional containing the reservation if found
     */
    public Optional<Reservation> findById(int reservationId) {

        ValidationUtils.requirePositiveId(
                reservationId, "Reservation ID");

        return reservationRepository.findById(reservationId);
    }

    /**
     * Retrieves all reservations.
     *
     * @return a list of all reservations
     */
    public List<Reservation> findAll() {

        return reservationRepository.findAll();
    }

    /**
     * Updates an existing reservation and validates
     * its current room assignments.
     *
     * @param reservation the updated reservation
     * @return true if a row is affected, false if not found
     * @throws ValidationException if the update violates
     *         reservation business rules
     */
    public boolean update(Reservation reservation) {

        validateReservation(reservation);

        ValidationUtils.requirePositiveId(
                reservation.reservationId(), "Reservation ID");

        Optional<Reservation> result =
                reservationRepository.findById(
                        reservation.reservationId());

        if (result.isEmpty()) {
            return false;
        }

        Reservation existing = result.get();

        requireEditable(existing);

        validateStatusTransition(
                existing.status(), reservation.status());

        validateRelationships(reservation);

        if (existing.hotelId() != reservation.hotelId()) {

            throw new ValidationException(
                    "Cannot change the hotel of an existing reservation.");
        }

        List<ReservationRoom> assignments =
                reservationRoomRepository.findByReservationId(
                        reservation.reservationId());

        if (assignments.isEmpty()) {

            throw new ValidationException(
                    "A reservation must include at least one room.");
        }

        for (ReservationRoom assignment : assignments) {

            validateAssignment(
                    reservation,
                    assignment,
                    reservation.reservationId());
        }

        if (isActive(reservation.status())) {

            validateOccupancy(reservation, assignments);
        }

        return reservationRepository.update(reservation);
    }

    /**
     * Deletes a reservation and its room assignments.
     * Reservations with payments cannot be deleted.
     *
     * @param reservationId the reservation ID
     * @return true if deleted, false if not found
     * @throws ValidationException if a payment exists
     *         or an association cannot be deleted
     */
    public boolean delete(int reservationId) {

        ValidationUtils.requirePositiveId(
                reservationId, "Reservation ID");

        if (reservationRepository
                .findById(reservationId).isEmpty()) {

            return false;
        }

        if (paymentRepository
                .findByReservationId(reservationId).isPresent()) {

            throw new ValidationException(
                    "Cannot delete a reservation with a payment.");
        }

        List<ReservationRoom> assignments =
                reservationRoomRepository.findByReservationId(
                        reservationId);

        for (ReservationRoom assignment : assignments) {

            boolean deleted = reservationRoomRepository.delete(
                    reservationId, assignment.roomId());

            if (!deleted) {

                throw new ValidationException(
                        "Failed to delete room assignment.");
            }
        }

        return reservationRepository.delete(reservationId);
    }

    /**
     * Searches for reservations using optional filters.
     *
     * @param hotelId the hotel ID, or null
     * @param guestId the guest ID, or null
     * @param status the reservation status, or null
     * @param fromDate the optional beginning of the search period
     * @param toDate the optional end of the search period
     * @return a list of matching reservations
     */
    public List<Reservation> search(
            Integer hotelId,
            Integer guestId,
            ReservationStatus status,
            LocalDate fromDate,
            LocalDate toDate) {

        if (hotelId != null) {

            ValidationUtils.requirePositiveId(
                    hotelId, "Hotel ID");
        }

        if (guestId != null) {

            ValidationUtils.requirePositiveId(
                    guestId, "Guest ID");
        }

        if (fromDate != null && toDate != null) {

            ValidationUtils.requireDateRange(
                    fromDate, toDate);
        }

        return reservationRepository.search(
                hotelId,
                guestId,
                status,
                fromDate,
                toDate
        );
    }

    /**
     * Cancels a confirmed reservation without deleting
     * its historical information or room assignments.
     *
     * @param reservationId the reservation ID
     * @return true if cancelled, false if not found
     * @throws ValidationException if cancellation is not allowed
     */
    public boolean cancel(int reservationId) {

        ValidationUtils.requirePositiveId(
                reservationId, "Reservation ID");

        Optional<Reservation> result =
                reservationRepository.findById(reservationId);

        if (result.isEmpty()) {
            return false;
        }

        Reservation existing = result.get();

        validateStatusTransition(
                existing.status(),
                ReservationStatus.CANCELLED);

        if (existing.status() == ReservationStatus.CANCELLED) {
            return true;
        }

        Reservation cancelled = new Reservation(
                existing.reservationId(),
                existing.guestId(),
                existing.checkInDate(),
                existing.checkOutDate(),
                ReservationStatus.CANCELLED,
                existing.hotelId(),
                existing.reservationDate(),
                existing.numOfAdults(),
                existing.numOfChildren()
        );

        return reservationRepository.update(cancelled);
    }

    /**
     * Adds a room to an existing reservation.
     *
     * @param assignment the room assignment to add
     * @return true if the association is inserted
     * @throws ValidationException if the assignment is invalid
     */
    public boolean addRoom(ReservationRoom assignment) {

        ValidationUtils.requireNonNull(
                assignment, "Room assignment");

        Reservation reservation =
                requireReservation(assignment.reservationId());

        requireEditable(reservation);

        validateAssignment(
                reservation,
                assignment,
                reservation.reservationId());

        if (reservationRoomRepository.findById(
                assignment.reservationId(),
                assignment.roomId()).isPresent()) {

            throw new ValidationException(
                    "The room is already assigned to this reservation.");
        }

        return reservationRoomRepository.insert(assignment);
    }

    /**
     * Updates the nightly rate of an existing room assignment.
     *
     * @param assignment the association with its updated rate
     * @return true if a row is affected, false otherwise
     * @throws ValidationException if the update is invalid
     */
    public boolean updateRoom(ReservationRoom assignment) {

        ValidationUtils.requireNonNull(
                assignment, "Room assignment");

        Reservation reservation =
                requireReservation(assignment.reservationId());

        requireEditable(reservation);

        ValidationUtils.requirePositiveId(
                assignment.roomId(), "Room ID");

        ValidationUtils.requireMoney(
                assignment.nightlyRate(), "Nightly rate");

        return reservationRoomRepository.update(assignment);
    }

    /**
     * Removes a room assignment while ensuring that at least
     * one room remains and occupancy capacity is sufficient.
     *
     * @param reservationId the reservation ID
     * @param roomId the room ID
     * @return true if removed, false if not found
     * @throws ValidationException if removal violates
     *         reservation requirements
     */
    public boolean removeRoom(int reservationId, int roomId) {

        Reservation reservation =
                requireReservation(reservationId);

        requireEditable(reservation);

        ValidationUtils.requirePositiveId(
                roomId, "Room ID");

        List<ReservationRoom> remaining = new ArrayList<>(
                reservationRoomRepository.findByReservationId(
                        reservationId));

        boolean found = remaining.removeIf(
                assignment -> assignment.roomId() == roomId);

        if (!found) {
            return false;
        }

        if (remaining.isEmpty()) {

            throw new ValidationException(
                    "A reservation must include at least one room.");
        }

        validateOccupancy(reservation, remaining);

        return reservationRoomRepository.delete(
                reservationId, roomId);
    }

    /**
     * Retrieves all room association records for a reservation.
     *
     * @param reservationId the reservation ID
     * @return a list of room assignments and nightly rates
     */
    public List<ReservationRoom> getRoomAssignments(
            int reservationId) {

        ValidationUtils.requirePositiveId(
                reservationId, "Reservation ID");

        return reservationRoomRepository.findByReservationId(
                reservationId);
    }

    /**
     * Retrieves all rooms associated with a reservation.
     *
     * @param reservationId the reservation ID
     * @return a list of associated rooms
     */
    public List<Room> getRooms(int reservationId) {

        List<Room> rooms = new ArrayList<>();

        for (ReservationRoom assignment :
                getRoomAssignments(reservationId)) {

            roomRepository.findById(assignment.roomId())
                    .ifPresent(rooms::add);
        }

        return rooms;
    }

    /**
     * Retrieves the guest associated with a reservation.
     *
     * @param reservationId the reservation ID
     * @return an Optional containing the associated guest
     */
    public Optional<Guest> getGuest(int reservationId) {

        return findById(reservationId)
                .flatMap(reservation ->
                        guestRepository.findById(
                                reservation.guestId()));
    }

    /**
     * Retrieves the hotel associated with a reservation.
     *
     * @param reservationId the reservation ID
     * @return an Optional containing the associated hotel
     */
    public Optional<Hotel> getHotel(int reservationId) {

        return findById(reservationId)
                .flatMap(reservation ->
                        hotelRepository.findById(
                                reservation.hotelId()));
    }

    /**
     * Retrieves the payment associated with a reservation.
     *
     * @param reservationId the reservation ID
     * @return an Optional containing the associated payment
     */
    public Optional<Payment> getPayment(int reservationId) {

        ValidationUtils.requirePositiveId(
                reservationId, "Reservation ID");

        return paymentRepository.findByReservationId(
                reservationId);
    }

    /**
     * Retrieves combined reservation information using
     * the reservation details JOIN query.
     *
     * @param reservationId the reservation ID
     * @return a list of joined reservation detail rows
     */
    public List<ReservationDetails> getDetails(int reservationId) {

        ValidationUtils.requirePositiveId(
                reservationId, "Reservation ID");

        return reservationRepository.findDetails(reservationId);
    }

    /**
     * Calculates the total accommodation cost using
     * the agreed nightly rates and number of nights.
     *
     * @param reservationId the reservation ID
     * @return the total accommodation cost
     * @throws ValidationException if the reservation does not exist
     */
    public BigDecimal calculateTotalCost(int reservationId) {

        Reservation reservation =
                requireReservation(reservationId);

        BigDecimal totalNightlyRate = BigDecimal.ZERO;

        for (ReservationRoom assignment :
                getRoomAssignments(reservationId)) {

            totalNightlyRate = totalNightlyRate.add(
                    assignment.nightlyRate());
        }

        return totalNightlyRate.multiply(
                BigDecimal.valueOf(
                        reservation.numberOfNights()));
    }

    /**
     * Retrieves a reservation or rejects a nonexistent ID.
     *
     * @param reservationId the reservation ID
     * @return the existing reservation
     * @throws ValidationException if the reservation does not exist
     */
    private Reservation requireReservation(int reservationId) {

        return findById(reservationId)
                .orElseThrow(() -> new ValidationException(
                        "Reservation does not exist."));
    }

    /**
     * Determines whether a reservation has an active status.
     *
     * @param status the reservation status
     * @return true if confirmed or checked in
     */
    private boolean isActive(ReservationStatus status) {

        return status == ReservationStatus.CONFIRMED
                || status == ReservationStatus.CHECKED_IN;
    }

    /**
     * Ensures that reservation details can still be modified.
     *
     * @param reservation the reservation to check
     * @throws ValidationException if the reservation is terminal
     */
    private void requireEditable(Reservation reservation) {

        if (!isActive(reservation.status())) {

            throw new ValidationException(
                    "Completed or cancelled reservations "
                            + "cannot be modified.");
        }
    }

    /**
     * Validates a reservation's attributes.
     *
     * @param reservation the reservation to validate
     * @throws ValidationException if an attribute is invalid
     */
    private void validateReservation(Reservation reservation) {

        ValidationUtils.requireNonNull(
                reservation, "Reservation");

        ValidationUtils.requirePositiveId(
                reservation.guestId(), "Guest ID");

        ValidationUtils.requirePositiveId(
                reservation.hotelId(), "Hotel ID");

        ValidationUtils.requireDateRange(
                reservation.checkInDate(),
                reservation.checkOutDate());

        ValidationUtils.requireNonNull(
                reservation.status(), "Reservation status");

        ValidationUtils.requireRange(
                reservation.numOfAdults(),
                "Number of adults", 1, 255);

        ValidationUtils.requireRange(
                reservation.numOfChildren(),
                "Number of children", 0, 255);
    }

    /**
     * Validates the guest and hotel referenced by a reservation.
     *
     * @param reservation the reservation to validate
     * @throws ValidationException if a referenced record is missing
     */
    private void validateRelationships(
            Reservation reservation) {

        if (guestRepository
                .findById(reservation.guestId()).isEmpty()) {

            throw new ValidationException(
                    "Guest does not exist.");
        }

        if (hotelRepository
                .findById(reservation.hotelId()).isEmpty()) {

            throw new ValidationException(
                    "Hotel does not exist.");
        }
    }

    /**
     * Validates a room assignment, including hotel consistency
     * and availability for active reservations.
     *
     * @param reservation the associated reservation
     * @param assignment the requested room assignment
     * @param excludedReservationId the reservation to exclude
     *        from conflict checking, or zero for a new reservation
     * @throws ValidationException if the assignment is invalid
     */
    private void validateAssignment(
            Reservation reservation,
            ReservationRoom assignment,
            int excludedReservationId) {

        ValidationUtils.requirePositiveId(
                assignment.roomId(), "Room ID");

        ValidationUtils.requireMoney(
                assignment.nightlyRate(), "Nightly rate");

        Room room = roomRepository
                .findById(assignment.roomId())
                .orElseThrow(() -> new ValidationException(
                        "Room does not exist."));

        if (room.hotelId() != reservation.hotelId()) {

            throw new ValidationException(
                    "All assigned rooms must belong "
                            + "to the reservation's hotel.");
        }

        if (isActive(reservation.status())) {

            if (room.operationalStatus()
                    != OperationalStatus.OPERATIONAL) {

                throw new ValidationException(
                        "Room " + room.roomNumber()
                                + " is not operational.");
            }

            if (reservationRoomRepository.hasConflict(
                    room.roomId(),
                    excludedReservationId,
                    reservation.checkInDate(),
                    reservation.checkOutDate())) {

                throw new ValidationException(
                        "Room " + room.roomNumber()
                                + " is unavailable during "
                                + "the requested period.");
            }
        }
    }

    /**
     * Ensures that the assigned rooms can accommodate
     * the total number of adults and children.
     *
     * @param reservation the reservation to validate
     * @param assignments the proposed room assignments
     * @throws ValidationException if room capacity is insufficient
     *         or a referenced room or room type does not exist
     */
    private void validateOccupancy(
            Reservation reservation,
            List<ReservationRoom> assignments) {

        long capacity = 0;

        for (ReservationRoom assignment : assignments) {

            Room room = roomRepository
                    .findById(assignment.roomId())
                    .orElseThrow(() -> new ValidationException(
                            "Room does not exist."));

            RoomType roomType = roomTypeRepository
                    .findById(room.roomTypeId())
                    .orElseThrow(() -> new ValidationException(
                            "Room type does not exist."));

            capacity += roomType.maxOccupancy();
        }

        int guests = reservation.numOfAdults()
                + reservation.numOfChildren();

        if (guests > capacity) {

            throw new ValidationException(
                    "Insufficient room capacity. Guests: "
                            + guests + ", capacity: " + capacity);
        }
    }

    /**
     * Validates a reservation status transition.
     *
     * @param current the current reservation status
     * @param next the requested reservation status
     * @throws ValidationException if the transition is invalid
     */
    private void validateStatusTransition(
            ReservationStatus current,
            ReservationStatus next) {

        if (current == next) {
            return;
        }

        boolean valid = switch (current) {

            case CONFIRMED ->
                    next == ReservationStatus.CHECKED_IN
                            || next == ReservationStatus.CANCELLED;

            case CHECKED_IN ->
                    next == ReservationStatus.COMPLETED;

            case COMPLETED, CANCELLED -> false;
        };

        if (!valid) {

            throw new ValidationException(
                    "Invalid reservation status transition: "
                            + current + " -> " + next);
        }
    }

    /**
     * Retrieves all reservation room assignments.
     *
     * @return all reservation room assignments
     */
    public List<ReservationRoom> getAllRoomAssignments() {

        return reservationRoomRepository.findAll();
    }
}