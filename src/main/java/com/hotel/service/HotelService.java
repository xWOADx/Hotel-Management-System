package com.hotel.service;

import com.hotel.exception.ValidationException;
import com.hotel.model.*;
import com.hotel.repository.*;
import com.hotel.util.ValidationUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Provides hotel management services, including validation,
 * contact number management and relationship retrieval.
 */
public class HotelService {

    private final HotelRepository hotelRepository;
    private final HotelPhoneRepository hotelPhoneRepository;
    private final RoomRepository roomRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final EmployeeRepository employeeRepository;
    private final ReservationRepository reservationRepository;

    /**
     * Constructs the hotel service with its required repositories.
     *
     * @param hotelRepository the hotel repository
     * @param hotelPhoneRepository the hotel phone repository
     * @param roomRepository the room repository
     * @param roomTypeRepository the room type repository
     * @param employeeRepository the employee repository
     * @param reservationRepository the reservation repository
     */
    public HotelService(
            HotelRepository hotelRepository,
            HotelPhoneRepository hotelPhoneRepository,
            RoomRepository roomRepository,
            RoomTypeRepository roomTypeRepository,
            EmployeeRepository employeeRepository,
            ReservationRepository reservationRepository) {

        this.hotelRepository = hotelRepository;
        this.hotelPhoneRepository = hotelPhoneRepository;
        this.roomRepository = roomRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.employeeRepository = employeeRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * Creates a hotel with at least one contact number.
     *
     * @param hotel the hotel to create
     * @param phoneNumbers the hotel's contact numbers
     * @return the generated hotel ID
     * @throws ValidationException if the input is invalid
     */
    public int create(Hotel hotel, List<String> phoneNumbers) {

        validateHotel(hotel);

        ValidationUtils.requireNonNull(
                phoneNumbers, "Phone numbers");

        if (phoneNumbers.isEmpty()) {
            throw new ValidationException(
                    "A hotel must have at least one phone number.");
        }

        Set<String> uniqueNumbers = new HashSet<>();

        for (String phoneNumber : phoneNumbers) {

            ValidationUtils.requirePhoneNumber(phoneNumber);

            if (!uniqueNumbers.add(phoneNumber)) {
                throw new ValidationException(
                        "Duplicate phone number: " + phoneNumber);
            }
        }

        int hotelId = hotelRepository.insert(hotel);

        for (String phoneNumber : phoneNumbers) {

            boolean inserted = hotelPhoneRepository.insert(
                    new HotelPhone(hotelId, phoneNumber));

            if (!inserted) {

                throw new ValidationException(
                        "Failed to insert hotel phone number.");
            }
        }

        return hotelId;
    }

    /**
     * Retrieves a hotel by its unique ID.
     *
     * @param hotelId the ID of the hotel
     * @return an Optional containing the hotel if found
     */
    public Optional<Hotel> findById(int hotelId) {

        ValidationUtils.requirePositiveId(hotelId, "Hotel ID");

        return hotelRepository.findById(hotelId);
    }

    /**
     * Retrieves all hotels.
     *
     * @return a list of all hotels
     */
    public List<Hotel> findAll() {

        return hotelRepository.findAll();
    }

    /**
     * Updates an existing hotel's information.
     *
     * @param hotel the hotel containing updated information
     * @return true if a row is affected, false otherwise
     * @throws ValidationException if the input is invalid
     */
    public boolean update(Hotel hotel) {

        validateHotel(hotel);

        ValidationUtils.requirePositiveId(
                hotel.hotelId(), "Hotel ID");

        return hotelRepository.update(hotel);
    }

    /**
     * Deletes a hotel and its contact numbers.
     * Hotels with associated entity records cannot be deleted.
     *
     * @param hotelId the ID of the hotel
     * @return true if the hotel is deleted, false if not found
     * @throws ValidationException if associated records exist
     */
    public boolean delete(int hotelId) {

        ValidationUtils.requirePositiveId(hotelId, "Hotel ID");

        if (hotelRepository.findById(hotelId).isEmpty()) {
            return false;
        }

        if (!roomRepository.findByHotelId(hotelId).isEmpty()
                || !roomTypeRepository.findByHotelId(hotelId).isEmpty()
                || !employeeRepository.findByHotelId(hotelId).isEmpty()
                || !reservationRepository.findByHotelId(hotelId).isEmpty()) {

            throw new ValidationException(
                    "Cannot delete a hotel with associated records.");
        }

        List<HotelPhone> phoneNumbers =
                hotelPhoneRepository.findByHotelId(hotelId);

        for (HotelPhone phone : phoneNumbers) {

            boolean deleted = hotelPhoneRepository.delete(
                    hotelId, phone.phoneNumber());

            if (!deleted) {

                throw new ValidationException(
                        "Failed to delete hotel phone number.");
            }
        }

        return hotelRepository.delete(hotelId);
    }

    /**
     * Searches for hotels by name and city.
     *
     * @param name the optional hotel name search term
     * @param city the optional city search term
     * @return a list of matching hotels
     */
    public List<Hotel> search(String name, String city) {

        return hotelRepository.search(
                ValidationUtils.normalizeSearchTerm(name),
                ValidationUtils.normalizeSearchTerm(city)
        );
    }

    /**
     * Retrieves all contact numbers belonging to a hotel.
     *
     * @param hotelId the ID of the hotel
     * @return a list of hotel contact numbers
     */
    public List<HotelPhone> getPhoneNumbers(int hotelId) {

        ValidationUtils.requirePositiveId(hotelId, "Hotel ID");

        return hotelPhoneRepository.findByHotelId(hotelId);
    }

    /**
     * Adds a new contact number to a hotel.
     *
     * @param hotelId the ID of the hotel
     * @param phoneNumber the contact number to add
     * @return true if the contact number is inserted
     * @throws ValidationException if the input is invalid
     *         or the number already exists
     */
    public boolean addPhoneNumber(int hotelId,
                                  String phoneNumber) {

        ValidationUtils.requirePositiveId(hotelId, "Hotel ID");
        ValidationUtils.requirePhoneNumber(phoneNumber);

        requireHotelExists(hotelId);

        if (hotelPhoneRepository
                .findById(hotelId, phoneNumber).isPresent()) {

            throw new ValidationException(
                    "This phone number already exists.");
        }

        return hotelPhoneRepository.insert(
                new HotelPhone(hotelId, phoneNumber));
    }

    /**
     * Updates an existing hotel contact number.
     *
     * @param hotelId the ID of the hotel
     * @param oldPhoneNumber the existing contact number
     * @param newPhoneNumber the replacement contact number
     * @return true if a row is affected, false otherwise
     * @throws ValidationException if the input is invalid
     *         or the replacement number already exists
     */
    public boolean updatePhoneNumber(int hotelId,
                                     String oldPhoneNumber,
                                     String newPhoneNumber) {

        ValidationUtils.requirePositiveId(hotelId, "Hotel ID");
        ValidationUtils.requireText(
                oldPhoneNumber, "Old phone number", 20);
        ValidationUtils.requirePhoneNumber(newPhoneNumber);

        if (!oldPhoneNumber.equals(newPhoneNumber)
                && hotelPhoneRepository
                .findById(hotelId, newPhoneNumber).isPresent()) {

            throw new ValidationException(
                    "This phone number already exists.");
        }

        return hotelPhoneRepository.update(
                hotelId, oldPhoneNumber, newPhoneNumber);
    }

    /**
     * Deletes a hotel contact number while ensuring that
     * at least one contact number remains.
     *
     * @param hotelId the ID of the hotel
     * @param phoneNumber the contact number to delete
     * @return true if the number is deleted, false if not found
     * @throws ValidationException if it is the last contact number
     */
    public boolean deletePhoneNumber(int hotelId,
                                     String phoneNumber) {

        ValidationUtils.requirePositiveId(hotelId, "Hotel ID");
        ValidationUtils.requireText(
                phoneNumber, "Phone number", 20);

        if (hotelPhoneRepository
                .findById(hotelId, phoneNumber).isEmpty()) {

            return false;
        }

        if (hotelPhoneRepository
                .findByHotelId(hotelId).size() <= 1) {

            throw new ValidationException(
                    "A hotel must have at least one phone number.");
        }

        return hotelPhoneRepository.delete(hotelId, phoneNumber);
    }

    /**
     * Retrieves all rooms belonging to a hotel.
     *
     * @param hotelId the ID of the hotel
     * @return a list of associated rooms
     */
    public List<Room> getRooms(int hotelId) {

        ValidationUtils.requirePositiveId(hotelId, "Hotel ID");

        return roomRepository.findByHotelId(hotelId);
    }

    /**
     * Retrieves all room types offered by a hotel.
     *
     * @param hotelId the ID of the hotel
     * @return a list of associated room types
     */
    public List<RoomType> getRoomTypes(int hotelId) {

        ValidationUtils.requirePositiveId(hotelId, "Hotel ID");

        return roomTypeRepository.findByHotelId(hotelId);
    }

    /**
     * Retrieves all employees working at a hotel.
     *
     * @param hotelId the ID of the hotel
     * @return a list of associated employees
     */
    public List<Employee> getEmployees(int hotelId) {

        ValidationUtils.requirePositiveId(hotelId, "Hotel ID");

        return employeeRepository.findByHotelId(hotelId);
    }

    /**
     * Retrieves all reservations belonging to a hotel.
     *
     * @param hotelId the ID of the hotel
     * @return a list of associated reservations
     */
    public List<Reservation> getReservations(int hotelId) {

        ValidationUtils.requirePositiveId(hotelId, "Hotel ID");

        return reservationRepository.findByHotelId(hotelId);
    }

    /**
     * Ensures that a hotel exists in the database.
     *
     * @param hotelId the ID of the hotel
     * @throws ValidationException if the hotel does not exist
     */
    private void requireHotelExists(int hotelId) {

        if (hotelRepository.findById(hotelId).isEmpty()) {
            throw new ValidationException("Hotel does not exist.");
        }
    }

    /**
     * Validates hotel attributes against system requirements.
     *
     * @param hotel the hotel to validate
     * @throws ValidationException if an attribute is invalid
     */
    private void validateHotel(Hotel hotel) {

        ValidationUtils.requireNonNull(hotel, "Hotel");

        ValidationUtils.requireText(
                hotel.name(), "Hotel name", 255);

        ValidationUtils.requireText(
                hotel.country(), "Country", 60);

        ValidationUtils.requireText(
                hotel.region(), "Region", 60);

        ValidationUtils.requireText(
                hotel.city(), "City", 60);

        ValidationUtils.requireText(
                hotel.street(), "Street", 60);

        if (hotel.starRating() != null) {

            ValidationUtils.requireRange(
                    hotel.starRating(), "Star rating", 1, 5);
        }
    }

    /**
     * Retrieves all hotel phone numbers.
     *
     * @return all hotel phone records
     */
    public List<HotelPhone> getAllPhoneNumbers() {

        return hotelPhoneRepository.findAll();
    }
}