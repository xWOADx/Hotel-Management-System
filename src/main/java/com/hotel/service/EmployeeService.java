package com.hotel.service;

import com.hotel.exception.ValidationException;
import com.hotel.model.Employee;
import com.hotel.model.Hotel;
import com.hotel.repository.EmployeeRepository;
import com.hotel.repository.HotelRepository;
import com.hotel.util.ValidationUtils;

import java.util.List;
import java.util.Optional;

/**
 * Provides employee management services, including validation,
 * searching and hotel relationship retrieval.
 */
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final HotelRepository hotelRepository;

    /**
     * Constructs the employee service with its required repositories.
     *
     * @param employeeRepository the employee repository
     * @param hotelRepository the hotel repository
     */
    public EmployeeService(
            EmployeeRepository employeeRepository,
            HotelRepository hotelRepository) {

        this.employeeRepository = employeeRepository;
        this.hotelRepository = hotelRepository;
    }

    /**
     * Registers a new employee.
     *
     * @param employee the employee to register
     * @return the generated employee ID
     * @throws ValidationException if the input is invalid
     *         or the associated hotel does not exist
     */
    public int create(Employee employee) {

        Employee normalized = validateAndNormalize(employee);

        requireHotelExists(normalized.hotelId());

        return employeeRepository.insert(normalized);
    }

    /**
     * Retrieves an employee by their unique ID.
     *
     * @param employeeId the ID of the employee
     * @return an Optional containing the employee if found
     */
    public Optional<Employee> findById(int employeeId) {

        ValidationUtils.requirePositiveId(
                employeeId, "Employee ID");

        return employeeRepository.findById(employeeId);
    }

    /**
     * Retrieves all employees.
     *
     * @return a list of all employees
     */
    public List<Employee> findAll() {

        return employeeRepository.findAll();
    }

    /**
     * Updates an existing employee's information.
     *
     * @param employee the employee containing updated information
     * @return true if a row is affected, false otherwise
     * @throws ValidationException if the input is invalid
     *         or the associated hotel does not exist
     */
    public boolean update(Employee employee) {

        Employee normalized = validateAndNormalize(employee);

        ValidationUtils.requirePositiveId(
                normalized.employeeId(), "Employee ID");

        requireHotelExists(normalized.hotelId());

        return employeeRepository.update(normalized);
    }

    /**
     * Deletes an employee by their unique ID.
     *
     * @param employeeId the ID of the employee
     * @return true if deleted, false if not found
     */
    public boolean delete(int employeeId) {

        ValidationUtils.requirePositiveId(
                employeeId, "Employee ID");

        return employeeRepository.delete(employeeId);
    }

    /**
     * Searches for employees using optional filters.
     *
     * @param hotelId the hotel ID, or null to ignore this filter
     * @param name the optional employee name search term
     * @param idNumber the optional ID number search term
     * @return a list of matching employees
     */
    public List<Employee> search(
            Integer hotelId,
            String name,
            String idNumber) {

        if (hotelId != null) {

            ValidationUtils.requirePositiveId(
                    hotelId, "Hotel ID");
        }

        return employeeRepository.search(
                hotelId,
                ValidationUtils.normalizeSearchTerm(name),
                ValidationUtils.normalizeSearchTerm(idNumber)
        );
    }

    /**
     * Retrieves the hotel associated with an employee.
     *
     * @param employeeId the ID of the employee
     * @return an Optional containing the associated hotel
     */
    public Optional<Hotel> getHotel(int employeeId) {

        return findById(employeeId)
                .flatMap(employee ->
                        hotelRepository.findById(
                                employee.hotelId()));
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
     * Validates employee attributes and normalizes
     * the optional email address.
     *
     * @param employee the employee to validate
     * @return the validated and normalized employee
     * @throws ValidationException if an attribute is invalid
     */
    private Employee validateAndNormalize(Employee employee) {

        ValidationUtils.requireNonNull(
                employee, "Employee");

        ValidationUtils.requirePositiveId(
                employee.hotelId(), "Hotel ID");

        ValidationUtils.requireText(
                employee.firstName(), "First name", 50);

        ValidationUtils.requireText(
                employee.lastName(), "Last name", 50);

        ValidationUtils.requireText(
                employee.jobTitle(), "Job title", 50);

        ValidationUtils.requirePhoneNumber(
                employee.phoneNumber());

        ValidationUtils.requireText(
                employee.idNumber(), "ID number", 30);

        String email =
                ValidationUtils.normalizeOptionalText(
                        employee.email());

        ValidationUtils.validateEmail(email);

        return new Employee(
                employee.employeeId(),
                employee.hotelId(),
                employee.firstName(),
                employee.lastName(),
                employee.jobTitle(),
                employee.phoneNumber(),
                employee.idNumber(),
                email
        );
    }
}