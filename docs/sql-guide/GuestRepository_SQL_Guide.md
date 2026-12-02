# GuestRepository — SQL Implementation Guide

**Project:** Hotel Management System  
**Phase:** 6.8 — Repository Layer  
**Target:** `src/main/java/com/hotel/repository/GuestRepository.java`

## 1. Team responsibility

Complete only the six empty SQL strings marked TODO: SQL 1–6. The JDBC connection, parameter binding, execution, generated keys, result mapping and exception handling are already implemented. Do not change the Java signatures or parameter order. Use one unquoted `?` per bound value. Do not concatenate Java variables into SQL.

## 2. Table reference

Table: `guest`

| Column | Type | Constraints |
|---|---|---|
| GuestID | INT | PK, AUTO_INCREMENT |
| FirstName | VARCHAR(50) | NOT NULL |
| LastName | VARCHAR(50) | NOT NULL |
| Email | VARCHAR(100) | Nullable, UNIQUE |
| PhoneNumber | VARCHAR(20) | NOT NULL |
| IDNumber | VARCHAR(30) | NOT NULL, UNIQUE |

All SELECT methods must return all six columns with their original column labels. `mapRow()` relies on these labels.

## 3. SQL 1 — insert(Guest guest)

**Operation:** INSERT. **Placeholders:** 5.

| Position | Value |
|---|---|
| 1 | FirstName |
| 2 | LastName |
| 3 | Email |
| 4 | PhoneNumber |
| 5 | IDNumber |

Steps:
1. Target the guest table.
2. Specify the five non-key columns in the binding order above.
3. Supply one placeholder per column.
4. Omit GuestID so MySQL generates it automatically.

Expected result: one inserted row; JDBC retrieves the generated GuestID. A null email must remain SQL NULL. Duplicate ID numbers or non-null emails must be rejected by the database.

## 4. SQL 2 — findById(int guestId)

**Operation:** SELECT. **Placeholders:** 1.

| Position | Value |
|---|---|
| 1 | GuestID |

Steps: retrieve all guest columns and restrict the result to the supplied primary key using equality.

Expected result: zero or one row. Java returns an empty Optional when no row exists.

## 5. SQL 3 — findAll()

**Operation:** SELECT. **Placeholders:** 0.

Steps: retrieve all six guest columns without filtering. Optionally order by GuestID for predictable display.

Expected result: zero or more rows. Java returns an empty list if no guests exist.

## 6. SQL 4 — update(Guest guest)

**Operation:** UPDATE. **Placeholders:** 6.

| Position | Value |
|---|---|
| 1 | FirstName |
| 2 | LastName |
| 3 | Email |
| 4 | PhoneNumber |
| 5 | IDNumber |
| 6 | GuestID |

Steps:
1. Target the guest table.
2. Assign the five non-key attributes in the exact binding order.
3. Restrict the update by GuestID using the final placeholder.
4. Do not modify GuestID.

Expected result: at most one matching row. Java returns whether the JDBC update count is positive. Never omit the primary-key condition.

## 7. SQL 5 — delete(int guestId)

**Operation:** DELETE. **Placeholders:** 1.

| Position | Value |
|---|---|
| 1 | GuestID |

Steps: delete only the guest whose primary key equals the supplied value. Do not delete associated reservations or disable foreign key checks.

Expected result: one deleted row or zero if not found. Existing reservations prevent deletion under the current foreign key constraint.

## 8. SQL 6 — search(String name, String idNumber)

**Operation:** SELECT. **Placeholders:** 4.

| Position | Value |
|---|---|
| 1 | FirstName pattern |
| 2 | LastName pattern |
| 3 | Full name pattern |
| 4 | IDNumber pattern |

Steps:
1. Retrieve all guest columns.
2. Compare FirstName, LastName and the concatenation of FirstName, a space and LastName using LIKE.
3. Combine these three name conditions with OR and group them using parentheses.
4. Combine the grouped name condition with the IDNumber LIKE condition using AND.
5. Preserve the placeholder order above.

Java already surrounds each search term with `%`. Do not add quotes around placeholders or add extra wildcards. An empty input becomes `%%` and disables that filter because the relevant columns are non-null. SQL LIKE wildcard behavior applies to user-entered `%` and `_`.

Expected result: zero or more matching guests. Both inputs empty should retrieve all guests.

## 9. Relationship handling

Guest to Reservation is 1:N. Reservation retrieval by GuestID will be implemented in ReservationRepository, not duplicated here.

## 10. Testing checklist

- [ ] Insert a valid guest and verify generated ID.
- [ ] Insert two guests with distinct ID numbers and null emails.
- [ ] Verify duplicate IDNumber and duplicate non-null Email are rejected.
- [ ] Retrieve an existing and nonexistent GuestID.
- [ ] Retrieve all guests.
- [ ] Update one guest without changing its primary key or other guests.
- [ ] Search by first name, last name, full name and partial ID number.
- [ ] Verify combined name and ID filters, empty filters and no-match results.
- [ ] Delete a guest without reservations; verify a nonexistent ID returns false.
- [ ] Verify deleting a guest with reservations is rejected.
- [ ] Compile using `mvnw.cmd clean compile` and test against a development database.

**Submission:** Return the completed GuestRepository.java for SQL review and integration. This guide intentionally does not provide completed SQL statements.
