package com.hotel.service;

import com.hotel.exception.ValidationException;
import com.hotel.model.Guest;
import com.hotel.model.Reservation;
import com.hotel.repository.GuestRepository;
import com.hotel.repository.ReservationRepository;
import com.hotel.util.ValidationUtils;

import java.util.List;
import java.util.Optional;

/**
 * Provides guest management services, including validation,
 * searching and reservation history retrieval.
 */
public class GuestService {

    private final GuestRepository guestRepository;
    private final ReservationRepository reservationRepository;

    /**
     * Constructs the guest service with its required repositories.
     *
     * @param guestRepository the guest repository
     * @param reservationRepository the reservation repository
     */
    public GuestService(
            GuestRepository guestRepository,
            ReservationRepository reservationRepository) {

        this.guestRepository = guestRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * Registers a new guest.
     *
     * @param guest the guest to register
     * @return the generated guest ID
     * @throws ValidationException if the input is invalid
     */
    public int create(Guest guest) {

        Guest normalized = validateAndNormalize(guest);

        return guestRepository.insert(normalized);
    }

    /**
     * Retrieves a guest by their unique ID.
     *
     * @param guestId the ID of the guest
     * @return an Optional containing the guest if found
     */
    public Optional<Guest> findById(int guestId) {

        ValidationUtils.requirePositiveId(
                guestId, "Guest ID");

        return guestRepository.findById(guestId);
    }

    /**
     * Retrieves all registered guests.
     *
     * @return a list of all guests
     */
    public List<Guest> findAll() {

        return guestRepository.findAll();
    }

    /**
     * Updates an existing guest's information.
     *
     * @param guest the guest containing updated information
     * @return true if a row is affected, false otherwise
     * @throws ValidationException if the input is invalid
     */
    public boolean update(Guest guest) {

        Guest normalized = validateAndNormalize(guest);

        ValidationUtils.requirePositiveId(
                normalized.guestId(), "Guest ID");

        return guestRepository.update(normalized);
    }

    /**
     * Deletes a guest if no reservations reference them.
     *
     * @param guestId the ID of the guest
     * @return true if deleted, false if not found
     * @throws ValidationException if associated reservations exist
     */
    public boolean delete(int guestId) {

        ValidationUtils.requirePositiveId(
                guestId, "Guest ID");

        if (!reservationRepository
                .findByGuestId(guestId).isEmpty()) {

            throw new ValidationException(
                    "Cannot delete a guest with associated reservations.");
        }

        return guestRepository.delete(guestId);
    }

    /**
     * Searches for guests by name and ID number.
     *
     * @param name the optional guest name search term
     * @param idNumber the optional ID number search term
     * @return a list of matching guests
     */
    public List<Guest> search(String name,
                              String idNumber) {

        return guestRepository.search(
                ValidationUtils.normalizeSearchTerm(name),
                ValidationUtils.normalizeSearchTerm(idNumber)
        );
    }

    /**
     * Retrieves all reservations associated with a guest,
     * including historical and cancelled reservations.
     *
     * @param guestId the ID of the guest
     * @return a list of associated reservations
     */
    public List<Reservation> getReservations(int guestId) {

        ValidationUtils.requirePositiveId(
                guestId, "Guest ID");

        return reservationRepository.findByGuestId(guestId);
    }

    /**
     * Validates guest attributes and normalizes
     * the optional email address.
     *
     * @param guest the guest to validate
     * @return the validated and normalized guest
     * @throws ValidationException if an attribute is invalid
     */
    private Guest validateAndNormalize(Guest guest) {

        ValidationUtils.requireNonNull(guest, "Guest");

        ValidationUtils.requireText(
                guest.firstName(), "First name", 50);

        ValidationUtils.requireText(
                guest.lastName(), "Last name", 50);

        ValidationUtils.requirePhoneNumber(
                guest.phoneNumber());

        ValidationUtils.requireText(
                guest.idNumber(), "ID number", 30);

        String email =
                ValidationUtils.normalizeOptionalText(
                        guest.email());

        ValidationUtils.validateEmail(email);

        return new Guest(
                guest.guestId(),
                guest.firstName(),
                guest.lastName(),
                email,
                guest.phoneNumber(),
                guest.idNumber()
        );
    }
}