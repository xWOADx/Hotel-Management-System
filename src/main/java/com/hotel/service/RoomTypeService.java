package com.hotel.service;

import com.hotel.exception.ValidationException;
import com.hotel.model.Hotel;
import com.hotel.model.Room;
import com.hotel.model.RoomType;
import com.hotel.repository.HotelRepository;
import com.hotel.repository.RoomRepository;
import com.hotel.repository.RoomTypeRepository;
import com.hotel.util.ValidationUtils;

import java.util.List;
import java.util.Optional;

/**
 * Provides room type management services, including validation,
 * searching and relationship retrieval.
 */
public class RoomTypeService {

    private final RoomTypeRepository roomTypeRepository;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;

    /**
     * Constructs the room type service with its required repositories.
     *
     * @param roomTypeRepository the room type repository
     * @param hotelRepository the hotel repository
     * @param roomRepository the room repository
     */
    public RoomTypeService(
            RoomTypeRepository roomTypeRepository,
            HotelRepository hotelRepository,
            RoomRepository roomRepository) {

        this.roomTypeRepository = roomTypeRepository;
        this.hotelRepository = hotelRepository;
        this.roomRepository = roomRepository;
    }

    /**
     * Creates a new room type.
     *
     * @param roomType the room type to create
     * @return the generated room type ID
     * @throws ValidationException if the input is invalid
     */
    public int create(RoomType roomType) {

        RoomType normalized = validateAndNormalize(roomType);

        requireHotelExists(normalized.hotelId());

        return roomTypeRepository.insert(normalized);
    }

    /**
     * Retrieves a room type by its unique ID.
     *
     * @param roomTypeId the ID of the room type
     * @return an Optional containing the room type if found
     */
    public Optional<RoomType> findById(int roomTypeId) {

        ValidationUtils.requirePositiveId(
                roomTypeId, "Room type ID");

        return roomTypeRepository.findById(roomTypeId);
    }

    /**
     * Retrieves all room types.
     *
     * @return a list of all room types
     */
    public List<RoomType> findAll() {

        return roomTypeRepository.findAll();
    }

    /**
     * Updates an existing room type.
     *
     * @param roomType the room type containing updated information
     * @return true if a row is affected, false otherwise
     * @throws ValidationException if the input is invalid
     *         or an invalid hotel reassignment is attempted
     */
    public boolean update(RoomType roomType) {

        RoomType normalized = validateAndNormalize(roomType);

        ValidationUtils.requirePositiveId(
                normalized.roomTypeId(), "Room type ID");

        Optional<RoomType> existing =
                roomTypeRepository.findById(normalized.roomTypeId());

        if (existing.isEmpty()) {
            return false;
        }

        requireHotelExists(normalized.hotelId());

        if (existing.get().hotelId() != normalized.hotelId()
                && !roomRepository.findByRoomTypeId(
                normalized.roomTypeId()).isEmpty()) {

            throw new ValidationException(
                    "Cannot change the hotel of a room type "
                            + "that has associated rooms.");
        }

        return roomTypeRepository.update(normalized);
    }

    /**
     * Deletes a room type if no rooms reference it.
     *
     * @param roomTypeId the ID of the room type
     * @return true if deleted, false if not found
     * @throws ValidationException if associated rooms exist
     */
    public boolean delete(int roomTypeId) {

        ValidationUtils.requirePositiveId(
                roomTypeId, "Room type ID");

        if (!roomRepository.findByRoomTypeId(
                roomTypeId).isEmpty()) {

            throw new ValidationException(
                    "Cannot delete a room type with associated rooms.");
        }

        return roomTypeRepository.delete(roomTypeId);
    }

    /**
     * Searches for room types using optional filters.
     *
     * @param hotelId the hotel ID, or null to ignore this filter
     * @param typeName the optional room type name search term
     * @return a list of matching room types
     */
    public List<RoomType> search(Integer hotelId,
                                 String typeName) {

        if (hotelId != null) {

            ValidationUtils.requirePositiveId(
                    hotelId, "Hotel ID");
        }

        return roomTypeRepository.search(
                hotelId,
                ValidationUtils.normalizeSearchTerm(typeName)
        );
    }

    /**
     * Retrieves all rooms associated with a room type.
     *
     * @param roomTypeId the ID of the room type
     * @return a list of associated rooms
     */
    public List<Room> getRooms(int roomTypeId) {

        ValidationUtils.requirePositiveId(
                roomTypeId, "Room type ID");

        return roomRepository.findByRoomTypeId(roomTypeId);
    }

    /**
     * Retrieves the hotel associated with a room type.
     *
     * @param roomTypeId the ID of the room type
     * @return an Optional containing the associated hotel
     */
    public Optional<Hotel> getHotel(int roomTypeId) {

        ValidationUtils.requirePositiveId(
                roomTypeId, "Room type ID");

        return roomTypeRepository.findById(roomTypeId)
                .flatMap(roomType ->
                        hotelRepository.findById(roomType.hotelId()));
    }

    /**
     * Ensures that a hotel exists in the database.
     *
     * @param hotelId the ID of the hotel
     * @throws ValidationException if the hotel does not exist
     */
    private void requireHotelExists(int hotelId) {

        if (hotelRepository.findById(hotelId).isEmpty()) {

            throw new ValidationException(
                    "Hotel does not exist.");
        }
    }

    /**
     * Validates room type attributes and normalizes
     * the optional description.
     *
     * @param roomType the room type to validate
     * @return the validated and normalized room type
     * @throws ValidationException if an attribute is invalid
     */
    private RoomType validateAndNormalize(RoomType roomType) {

        ValidationUtils.requireNonNull(
                roomType, "Room type");

        ValidationUtils.requirePositiveId(
                roomType.hotelId(), "Hotel ID");

        ValidationUtils.requireText(
                roomType.typeName(), "Type name", 100);

        String description =
                ValidationUtils.normalizeOptionalText(
                        roomType.description());

        ValidationUtils.validateLength(
                description, "Description", 255);

        ValidationUtils.requireRange(
                roomType.maxOccupancy(),
                "Maximum occupancy", 1, 255);

        ValidationUtils.requireMoney(
                roomType.basePrice(), "Base price");

        return new RoomType(
                roomType.roomTypeId(),
                roomType.hotelId(),
                roomType.typeName(),
                description,
                roomType.maxOccupancy(),
                roomType.basePrice()
        );
    }
}