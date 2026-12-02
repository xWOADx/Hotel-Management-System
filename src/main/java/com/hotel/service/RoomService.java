package com.hotel.service;

import com.hotel.exception.ValidationException;
import com.hotel.model.*;
import com.hotel.repository.*;
import com.hotel.util.ValidationUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Provides room management services, including validation,
 * availability checking and relationship retrieval.
 */
public class RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationRoomRepository reservationRoomRepository;

    /**
     * Constructs the room service with its required repositories.
     *
     * @param roomRepository the room repository
     * @param hotelRepository the hotel repository
     * @param roomTypeRepository the room type repository
     * @param reservationRepository the reservation repository
     * @param reservationRoomRepository the reservation-room repository
     */
    public RoomService(
            RoomRepository roomRepository,
            HotelRepository hotelRepository,
            RoomTypeRepository roomTypeRepository,
            ReservationRepository reservationRepository,
            ReservationRoomRepository reservationRoomRepository) {

        this.roomRepository = roomRepository;
        this.hotelRepository = hotelRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.reservationRepository = reservationRepository;
        this.reservationRoomRepository = reservationRoomRepository;
    }

    /**
     * Creates a new room.
     *
     * @param room the room to create
     * @return the generated room ID
     * @throws ValidationException if the input is invalid
     */
    public int create(Room room) {

        validateRoom(room);
        validateRelationships(room);

        return roomRepository.insert(room);
    }

    /**
     * Retrieves a room by its unique ID.
     *
     * @param roomId the ID of the room
     * @return an Optional containing the room if found
     */
    public Optional<Room> findById(int roomId) {

        ValidationUtils.requirePositiveId(roomId, "Room ID");

        return roomRepository.findById(roomId);
    }

    /**
     * Retrieves all rooms.
     *
     * @return a list of all rooms
     */
    public List<Room> findAll() {

        return roomRepository.findAll();
    }

    /**
     * Updates an existing room.
     *
     * @param room the room containing updated information
     * @return true if a row is affected, false otherwise
     * @throws ValidationException if the input is invalid
     *         or an invalid hotel reassignment is attempted
     */
    public boolean update(Room room) {

        validateRoom(room);

        ValidationUtils.requirePositiveId(
                room.roomId(), "Room ID");

        Optional<Room> existing =
                roomRepository.findById(room.roomId());

        if (existing.isEmpty()) {
            return false;
        }

        validateRelationships(room);

        if (existing.get().hotelId() != room.hotelId()
                && !reservationRoomRepository
                .findByRoomId(room.roomId()).isEmpty()) {

            throw new ValidationException(
                    "Cannot transfer a room with associated "
                            + "reservations to another hotel.");
        }

        return roomRepository.update(room);
    }

    /**
     * Deletes a room if no reservations reference it.
     *
     * @param roomId the ID of the room
     * @return true if deleted, false if not found
     * @throws ValidationException if associated reservations exist
     */
    public boolean delete(int roomId) {

        ValidationUtils.requirePositiveId(roomId, "Room ID");

        if (!reservationRoomRepository
                .findByRoomId(roomId).isEmpty()) {

            throw new ValidationException(
                    "Cannot delete a room with associated reservations.");
        }

        return roomRepository.delete(roomId);
    }

    /**
     * Searches for rooms using optional filters.
     *
     * @param hotelId the hotel ID, or null to ignore this filter
     * @param roomNumber the optional room number search term
     * @param roomTypeId the room type ID, or null to ignore this filter
     * @param status the operational status, or null to ignore this filter
     * @return a list of matching rooms
     */
    public List<Room> search(Integer hotelId,
                             String roomNumber,
                             Integer roomTypeId,
                             OperationalStatus status) {

        if (hotelId != null) {

            ValidationUtils.requirePositiveId(
                    hotelId, "Hotel ID");
        }

        if (roomTypeId != null) {

            ValidationUtils.requirePositiveId(
                    roomTypeId, "Room type ID");
        }

        return roomRepository.search(
                hotelId,
                ValidationUtils.normalizeSearchTerm(roomNumber),
                roomTypeId,
                status
        );
    }

    /**
     * Retrieves operational rooms that are available
     * during the specified reservation period.
     *
     * @param hotelId the ID of the hotel
     * @param checkInDate the requested check-in date
     * @param checkOutDate the requested check-out date
     * @return a list of available rooms
     * @throws ValidationException if the hotel or dates are invalid
     */
    public List<Room> findAvailableRooms(
            int hotelId,
            LocalDate checkInDate,
            LocalDate checkOutDate) {

        ValidationUtils.requirePositiveId(
                hotelId, "Hotel ID");

        ValidationUtils.requireDateRange(
                checkInDate, checkOutDate);

        if (hotelRepository.findById(hotelId).isEmpty()) {

            throw new ValidationException(
                    "Hotel does not exist.");
        }

        return roomRepository.findAvailableRooms(
                hotelId, checkInDate, checkOutDate);
    }

    /**
     * Retrieves the hotel associated with a room.
     *
     * @param roomId the ID of the room
     * @return an Optional containing the associated hotel
     */
    public Optional<Hotel> getHotel(int roomId) {

        ValidationUtils.requirePositiveId(roomId, "Room ID");

        return roomRepository.findById(roomId)
                .flatMap(room ->
                        hotelRepository.findById(room.hotelId()));
    }

    /**
     * Retrieves the room type associated with a room.
     *
     * @param roomId the ID of the room
     * @return an Optional containing the associated room type
     */
    public Optional<RoomType> getRoomType(int roomId) {

        ValidationUtils.requirePositiveId(roomId, "Room ID");

        return roomRepository.findById(roomId)
                .flatMap(room ->
                        roomTypeRepository.findById(room.roomTypeId()));
    }

    /**
     * Retrieves all reservations associated with a room,
     * including historical reservations.
     *
     * @param roomId the ID of the room
     * @return a list of associated reservations
     */
    public List<Reservation> getReservations(int roomId) {

        ValidationUtils.requirePositiveId(roomId, "Room ID");

        List<Reservation> reservations = new ArrayList<>();

        List<ReservationRoom> assignments =
                reservationRoomRepository.findByRoomId(roomId);

        for (ReservationRoom assignment : assignments) {

            reservationRepository
                    .findById(assignment.reservationId())
                    .ifPresent(reservations::add);
        }

        return reservations;
    }

    /**
     * Retrieves all reservation-room association records
     * belonging to a room, including their nightly rates.
     *
     * @param roomId the ID of the room
     * @return a list of reservation-room associations
     */
    public List<ReservationRoom> getReservationAssignments(
            int roomId) {

        ValidationUtils.requirePositiveId(roomId, "Room ID");

        return reservationRoomRepository.findByRoomId(roomId);
    }

    /**
     * Validates the hotel and room type associated with a room.
     *
     * @param room the room whose relationships are validated
     * @throws ValidationException if a referenced record does not
     *         exist or the room type belongs to another hotel
     */
    private void validateRelationships(Room room) {

        if (hotelRepository.findById(room.hotelId()).isEmpty()) {

            throw new ValidationException(
                    "Hotel does not exist.");
        }

        RoomType roomType = roomTypeRepository
                .findById(room.roomTypeId())
                .orElseThrow(() -> new ValidationException(
                        "Room type does not exist."));

        if (roomType.hotelId() != room.hotelId()) {

            throw new ValidationException(
                    "The room type must belong to the same hotel "
                            + "as the room.");
        }
    }

    /**
     * Validates room attributes against system requirements.
     *
     * @param room the room to validate
     * @throws ValidationException if an attribute is invalid
     */
    private void validateRoom(Room room) {

        ValidationUtils.requireNonNull(room, "Room");

        ValidationUtils.requirePositiveId(
                room.hotelId(), "Hotel ID");

        ValidationUtils.requireText(
                room.roomNumber(), "Room number", 10);

        ValidationUtils.requireRange(
                room.floor(), "Floor",
                Short.MIN_VALUE, Short.MAX_VALUE);

        ValidationUtils.requirePositiveId(
                room.roomTypeId(), "Room type ID");

        ValidationUtils.requireNonNull(
                room.operationalStatus(), "Operational status");
    }
}