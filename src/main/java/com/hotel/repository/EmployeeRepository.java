package com.hotel.repository;

import com.hotel.database.ConnectionFactory;
import com.hotel.exception.DatabaseException;
import com.hotel.model.Employee;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Provides database access operations for employees.
 */
public class EmployeeRepository {

    /**
     * Inserts a new employee into the database.
     *
     * @param employee the employee to insert
     * @return the generated employee ID
     * @throws DatabaseException if the insertion fails
     */
    public int insert(Employee employee) {

        String sql = """
                INSERT INTO employee
                (HotelID, FirstName, LastName, JobTitle,
                 PhoneNumber, IDNumber, Email)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, employee.hotelId());
            statement.setString(2, employee.firstName());
            statement.setString(3, employee.lastName());
            statement.setString(4, employee.jobTitle());
            statement.setString(5, employee.phoneNumber());
            statement.setString(6, employee.idNumber());
            statement.setString(7, employee.email());

            statement.executeUpdate();

            try (ResultSet rs = statement.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }

                throw new SQLException(
                        "Employee ID was not generated.");
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to insert employee.", e);
        }
    }

    /**
     * Retrieves an employee by their unique identifier.
     *
     * @param employeeId the employee identifier
     * @return the matching employee, if present
     * @throws DatabaseException if the retrieval fails
     */
    public Optional<Employee> findById(int employeeId) {

        String sql = """
                SELECT *
                FROM employee
                WHERE EmployeeID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, employeeId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve employee.", e);
        }
    }

    /**
     * Retrieves all employees from the database.
     *
     * @return a list of all employees
     * @throws DatabaseException if the retrieval fails
     */
    public List<Employee> findAll() {

        String sql = """
                SELECT *
                FROM employee
                ORDER BY EmployeeID
                """;

        List<Employee> employees = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                employees.add(mapRow(rs));
            }

            return employees;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve employees.", e);
        }
    }

    /**
     * Retrieves all employees associated with a hotel.
     *
     * @param hotelId the hotel identifier
     * @return all employees belonging to the hotel
     * @throws DatabaseException if the retrieval fails
     */
    public List<Employee> findByHotelId(int hotelId) {

        String sql = """
                SELECT *
                FROM employee
                WHERE HotelID = ?
                ORDER BY EmployeeID
                """;

        List<Employee> employees = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, hotelId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    employees.add(mapRow(rs));
                }

                return employees;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve employees for hotel.", e);
        }
    }

    /**
     * Updates an existing employee's information.
     *
     * @param employee the updated employee information
     * @return true if a record is affected
     * @throws DatabaseException if the update fails
     */
    public boolean update(Employee employee) {

        String sql = """
                UPDATE employee
                SET HotelID = ?,
                    FirstName = ?,
                    LastName = ?,
                    JobTitle = ?,
                    PhoneNumber = ?,
                    IDNumber = ?,
                    Email = ?
                WHERE EmployeeID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, employee.hotelId());
            statement.setString(2, employee.firstName());
            statement.setString(3, employee.lastName());
            statement.setString(4, employee.jobTitle());
            statement.setString(5, employee.phoneNumber());
            statement.setString(6, employee.idNumber());
            statement.setString(7, employee.email());
            statement.setInt(8, employee.employeeId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to update employee.", e);
        }
    }

    /**
     * Deletes an employee by their unique identifier.
     *
     * @param employeeId the employee identifier
     * @return true if the employee is deleted
     * @throws DatabaseException if the deletion fails
     */
    public boolean delete(int employeeId) {

        String sql = """
                DELETE FROM employee
                WHERE EmployeeID = ?
                """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, employeeId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to delete employee.", e);
        }
    }

    /**
     * Searches employees using optional hotel, name
     * and identity number filters.
     *
     * @param hotelId the hotel identifier, or null
     * @param name the employee name search term
     * @param idNumber the identity number search term
     * @return a list of matching employees
     * @throws DatabaseException if the search fails
     */
    public List<Employee> search(
            Integer hotelId,
            String name,
            String idNumber) {

        String sql = """
                SELECT *
                FROM employee
                WHERE (? IS NULL OR HotelID = ?)
                  AND (
                      FirstName LIKE ?
                      OR LastName LIKE ?
                      OR CONCAT(FirstName, ' ', LastName) LIKE ?
                  )
                  AND IDNumber LIKE ?
                ORDER BY EmployeeID
                """;

        List<Employee> employees = new ArrayList<>();

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, hotelId, Types.INTEGER);
            statement.setObject(2, hotelId, Types.INTEGER);

            String namePattern = "%" + name + "%";

            statement.setString(3, namePattern);
            statement.setString(4, namePattern);
            statement.setString(5, namePattern);
            statement.setString(6, "%" + idNumber + "%");

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    employees.add(mapRow(rs));
                }

                return employees;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to search employees.", e);
        }
    }

    /**
     * Maps the current ResultSet row to an Employee object.
     *
     * @param rs the ResultSet positioned at a valid row
     * @return the mapped employee record
     * @throws SQLException if a column cannot be retrieved
     */
    private Employee mapRow(ResultSet rs) throws SQLException {

        return new Employee(
                rs.getInt("EmployeeID"),
                rs.getInt("HotelID"),
                rs.getString("FirstName"),
                rs.getString("LastName"),
                rs.getString("JobTitle"),
                rs.getString("PhoneNumber"),
                rs.getString("IDNumber"),
                rs.getString("Email")
        );
    }
}