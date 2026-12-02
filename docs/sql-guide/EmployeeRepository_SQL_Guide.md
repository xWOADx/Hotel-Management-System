# EmployeeRepository — SQL Implementation Guide

## Objective
Complete the seven SQL strings marked TODO in `EmployeeRepository.java`. The JDBC implementation is already provided. Do not change parameter positions or result labels. Use MySQL prepared-statement placeholders (`?`), not concatenated user input.

## Table: employee

| Column | Type | Constraints |
|---|---|---|
| EmployeeID | INT | Primary key, auto increment |
| HotelID | INT | NOT NULL, foreign key to hotel |
| FirstName | VARCHAR(50) | NOT NULL |
| LastName | VARCHAR(50) | NOT NULL |
| JobTitle | VARCHAR(50) | NOT NULL |
| PhoneNumber | VARCHAR(20) | NOT NULL |
| IDNumber | VARCHAR(30) | NOT NULL, UNIQUE |
| Email | VARCHAR(100) | Nullable, UNIQUE |

All retrieval statements must return the eight columns above with their exact labels. Do not filter out employees with null emails.

## SQL 1 — insert(Employee employee)

Purpose: Insert one employee and let MySQL generate EmployeeID.

| Placeholder | Value |
|---|---|
| 1 | HotelID |
| 2 | FirstName |
| 3 | LastName |
| 4 | JobTitle |
| 5 | PhoneNumber |
| 6 | IDNumber |
| 7 | Email |

Steps: Specify the seven non-key columns in the given order. Supply one placeholder for each. Omit EmployeeID. The JDBC code retrieves the generated key. Invalid hotels and duplicate ID numbers or non-null emails must be rejected by the database.

## SQL 2 — findById(int employeeId)

Purpose: Retrieve one employee by primary key.

Placeholder 1: EmployeeID.

Steps: Select the eight employee columns. Filter by equality on EmployeeID. Return zero or one row; no aggregate or existence flag.

## SQL 3 — findAll()

Purpose: Retrieve all employees.

No placeholders. Select all eight employee columns without filtering. Ordering by EmployeeID is recommended for consistent display. Return zero or more rows.

## SQL 4 — findByHotelId(int hotelId)

Purpose: Implement the Hotel–Employee 1:N relationship display.

Placeholder 1: HotelID.

Steps: Select the eight employee columns and filter by HotelID equality. Return every matching employee, not just the first one. Do not use a row limit or filter by job title. An empty hotel returns zero rows.

## SQL 5 — update(Employee employee)

Purpose: Update one employee, preserving EmployeeID.

| Placeholder | Value |
|---|---|
| 1 | HotelID |
| 2 | FirstName |
| 3 | LastName |
| 4 | JobTitle |
| 5 | PhoneNumber |
| 6 | IDNumber |
| 7 | Email |
| 8 | EmployeeID |

Steps: Assign the seven mutable columns in the specified order. Restrict the update to the employee identified by placeholder 8. Do not modify the primary key. The JDBC method returns whether a row was affected.

## SQL 6 — delete(int employeeId)

Purpose: Delete one employee.

Placeholder 1: EmployeeID.

Steps: Delete from employee using equality on the primary key. Never omit the condition. Do not delete the associated hotel. The JDBC method returns whether a row was affected.

## SQL 7 — search(Integer hotelId, String name, String idNumber)

Purpose: Retrieve employees matching all enabled filters.

| Placeholder | Value |
|---|---|
| 1 | HotelID (null test) |
| 2 | HotelID (equality) |
| 3 | FirstName pattern |
| 4 | LastName pattern |
| 5 | Full name pattern |
| 6 | IDNumber pattern |

Steps:
1. Select all eight employee columns.
2. Create a grouped hotel condition: either the first parameter is NULL or HotelID equals the second parameter.
3. Create a grouped name condition: first name OR last name OR the full name (concatenate first and last name with one space) matches its respective LIKE pattern.
4. Apply a LIKE condition to IDNumber.
5. Combine the hotel, name and ID-number groups with AND. Preserve the exact placeholder order.

Java already adds percent wildcards to name and IDNumber. Empty search terms therefore match all non-null values. Do not add extra placeholders or wildcards. LIKE wildcard characters in user input retain their normal SQL meaning. Case sensitivity depends on database collation.

## Testing checklist

- Insert a valid employee and verify the generated ID.
- Insert an employee with null Email; repeat with a different IDNumber.
- Verify duplicate IDNumber, duplicate non-null Email and nonexistent HotelID are rejected.
- Retrieve an existing and nonexistent EmployeeID.
- Retrieve all employees and all employees of a selected hotel (including an empty hotel).
- Update an employee and transfer them to another valid hotel; verify the primary key is unchanged.
- Search by first name, last name, full name, partial IDNumber, hotel and combined filters.
- Search with null hotel and empty text filters; verify all employees are returned.
- Delete an existing employee and verify the hotel remains; delete a nonexistent employee and expect false.

## Delivery
Replace only the seven empty SQL strings. Verify each query against the actual database and run the Java application tests. No complete SQL solutions are supplied in this guide.
