package com.hotel.cli;

import com.hotel.exception.DatabaseException;
import com.hotel.exception.ValidationException;
import com.hotel.model.Employee;
import com.hotel.service.EmployeeService;

import java.util.Optional;

/**
 * Provides the command-line interface for employee management,
 * including CRUD operations, searching and relationship retrieval.
 */
public final class EmployeeMenu {

    private final EmployeeService employeeService;
    private final ConsoleInput input;

    /**
     * Constructs the employee management menu.
     *
     * @param employeeService the employee management service
     * @param input the shared console input handler
     */
    public EmployeeMenu(
            EmployeeService employeeService,
            ConsoleInput input) {

        this.employeeService = employeeService;
        this.input = input;
    }

    /**
     * Displays the employee management menu and processes
     * user selections until the user returns.
     */
    public void show() {

        while (true) {

            ConsoleOutput.header("EMPLOYEE MANAGEMENT");

            System.out.println("""
                    1. Register employee
                    2. Display all employees
                    3. Display employee details
                    4. Update employee
                    5. Delete employee
                    6. Search employees

                    0. Back to main menu
                    """);

            try {

                int choice = input.readInt("Enter your choice");

                switch (choice) {

                    case 1 -> createEmployee();
                    case 2 -> displayAllEmployees();
                    case 3 -> displayEmployeeDetails();
                    case 4 -> updateEmployee();
                    case 5 -> deleteEmployee();
                    case 6 -> searchEmployees();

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
     * Reads employee information and registers a new employee.
     */
    private void createEmployee() {

        ConsoleOutput.header("REGISTER EMPLOYEE");

        Employee employee = readEmployee(0);

        int employeeId = employeeService.create(employee);

        ConsoleOutput.success(
                "Employee registered successfully. ID: "
                        + employeeId);
    }

    /**
     * Displays all registered employees.
     */
    private void displayAllEmployees() {

        ConsoleOutput.header("ALL EMPLOYEES");

        ConsoleOutput.printList(
                employeeService.findAll());
    }

    /**
     * Displays an employee's information and associated hotel.
     */
    private void displayEmployeeDetails() {

        ConsoleOutput.header("EMPLOYEE DETAILS");

        int employeeId = input.readInt("Employee ID");

        Optional<Employee> result =
                employeeService.findById(employeeId);

        if (result.isEmpty()) {

            ConsoleOutput.info("Employee not found.");
            return;
        }

        ConsoleOutput.header("EMPLOYEE INFORMATION");

        ConsoleOutput.printRecord(result.get());

        ConsoleOutput.header("ASSOCIATED HOTEL");

        ConsoleOutput.printOptional(
                employeeService.getHotel(employeeId));
    }

    /**
     * Reads updated information for an existing employee.
     */
    private void updateEmployee() {

        ConsoleOutput.header("UPDATE EMPLOYEE");

        int employeeId = input.readInt("Employee ID");

        Optional<Employee> result =
                employeeService.findById(employeeId);

        if (result.isEmpty()) {

            ConsoleOutput.info("Employee not found.");
            return;
        }

        ConsoleOutput.info("Current employee information:");

        ConsoleOutput.printRecord(result.get());

        Employee updated = readEmployee(employeeId);

        ConsoleOutput.printResult(
                employeeService.update(updated),
                "Employee updated successfully.");
    }

    /**
     * Deletes an existing employee after user confirmation.
     */
    private void deleteEmployee() {

        ConsoleOutput.header("DELETE EMPLOYEE");

        int employeeId = input.readInt("Employee ID");

        if (input.confirm("Delete this employee?")) {

            ConsoleOutput.printResult(
                    employeeService.delete(employeeId),
                    "Employee deleted successfully.");

        } else {

            ConsoleOutput.info("Operation cancelled.");
        }
    }

    /**
     * Searches for employees using optional hotel ID,
     * employee name and identification number filters.
     */
    private void searchEmployees() {

        ConsoleOutput.header("SEARCH EMPLOYEES");

        Integer hotelId =
                input.readOptionalInt("Hotel ID");

        String name = input.readString(
                "Employee name (Enter to skip)");

        String idNumber = input.readString(
                "ID number (Enter to skip)");

        ConsoleOutput.printList(
                employeeService.search(
                        hotelId,
                        name,
                        idNumber
                )
        );
    }

    /**
     * Reads employee attributes for creation or update.
     *
     * @param employeeId the existing employee ID,
     *                   or zero for creation
     * @return the employee containing the entered information
     */
    private Employee readEmployee(int employeeId) {

        int hotelId = input.readInt("Hotel ID");

        String firstName = input.readString("First name");

        String lastName = input.readString("Last name");

        String jobTitle = input.readString("Job title");

        String phoneNumber = input.readString("Phone number");

        String idNumber = input.readString("ID number");

        String email = input.readString(
                "Email (Enter to skip)");

        return new Employee(
                employeeId,
                hotelId,
                firstName,
                lastName,
                jobTitle,
                phoneNumber,
                idNumber,
                email
        );
    }
}