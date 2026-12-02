# ReservationRepository — SQL Implementation Guide

CSC380 Hotel Management System | Phase 6.9

## Instructions

Complete only the eight empty SQL strings in ReservationRepository.java. Use MySQL syntax and positional `?` placeholders in the exact order below. Do not quote placeholders, concatenate values, or change Java parameter bindings. The Java code handles JDBC execution and mapping. No completed SQL solutions are provided.

## Table and result contract

Table: `reservation`. Every retrieval must return the following column labels: ReservationID, GuestID, CheckInDate, CheckOutDate, Status, HotelID, ReservationDate, NumOfAdults, NumOfChildren. Return full rows, not counts or partial projections. Status values: CONFIRMED, CHECKED_IN, COMPLETED, CANCELLED.

## SQL 1 — insert(Reservation)

Insert one reservation. Omit ReservationID (AUTO_INCREMENT) and ReservationDate (DEFAULT CURRENT_TIMESTAMP). Use seven placeholders:

| Position | Value |
|---:|---|
| 1 | GuestID |
| 2 | CheckInDate |
| 3 | CheckOutDate |
| 4 | Status |
| 5 | HotelID |
| 6 | NumOfAdults |
| 7 | NumOfChildren |

Expected: one inserted row and generated primary key returned through JDBC.

## SQL 2 — findById(int)

Retrieve a full row by exact ReservationID. Placeholder 1: ReservationID. Expected: zero or one row.

## SQL 3 — findAll()

Retrieve all reservation rows, including cancelled and completed records. No placeholders. Expected: zero or more rows.

## SQL 4 — findByHotelId(int)

Retrieve all reservations belonging to the given hotel, regardless of status. Placeholder 1: HotelID. Expected: zero or more rows. Supports Hotel–Reservation 1:N display.

## SQL 5 — findByGuestId(int)

Retrieve all reservations made by the given guest, regardless of status. Placeholder 1: GuestID. Expected: zero or more rows. Supports Guest–Reservation 1:N display.

## SQL 6 — update(Reservation)

Update the seven editable fields of exactly the row identified by ReservationID. Preserve ReservationDate and ReservationID.

| Position | Value |
|---:|---|
| 1 | GuestID |
| 2 | CheckInDate |
| 3 | CheckOutDate |
| 4 | Status |
| 5 | HotelID |
| 6 | NumOfAdults |
| 7 | NumOfChildren |
| 8 | ReservationID (row selector) |

Expected: JDBC update count; do not update unrelated rows.

## SQL 7 — delete(int)

Delete only the reservation matching ReservationID. Placeholder 1: ReservationID. Expected: zero or one affected row. Existing payment or reservation_room references may prevent deletion. Do not bypass foreign keys or delete related records in this statement.

## SQL 8 — search(Integer, Integer, ReservationStatus, LocalDate, LocalDate)

Return full reservation rows satisfying all enabled filters. Each nullable filter uses two placeholders: the first tests whether the input is null, the second performs the comparison. Combine the five optional filter groups with AND; parenthesize each group. Null disables only its own filter.

| Position | Value | Purpose |
|---:|---|---|
| 1 | HotelID | Null test |
| 2 | HotelID | Exact match |
| 3 | GuestID | Null test |
| 4 | GuestID | Exact match |
| 5 | Status | Null test |
| 6 | Status | Exact match |
| 7 | fromDate | Null test |
| 8 | fromDate | CheckOutDate strictly greater than boundary |
| 9 | toDate | Null test |
| 10 | toDate | CheckInDate strictly less than boundary |

Use half-open stay intervals: [check-in, check-out). A stay ending exactly at fromDate or beginning exactly at toDate does not overlap. Both boundaries null means no date restriction. Service validates that fromDate precedes toDate when both are supplied. Do not exclude any status unless the status filter requests it.

## mapRow(ResultSet)

No SQL required. This Java helper maps the nine result columns to Reservation, including LocalDate, LocalDateTime and ReservationStatus.

## Constraints and testing checklist

- [ ] Insert with valid existing guest and hotel; verify generated ID and creation timestamp.
- [ ] Find existing and nonexistent IDs; findAll returns all statuses.
- [ ] Hotel and guest relationship queries return all matching rows and no unrelated rows.
- [ ] Update preserves original ReservationDate and affects only the selected reservation.
- [ ] Invalid guest/hotel IDs, nonpositive adult count and checkout not after checkin are rejected by database constraints.
- [ ] Delete unreferenced reservation; referenced reservation is rejected by foreign keys.
- [ ] Search with all filters null returns all rows; test each filter alone and combined.
- [ ] Search overlapping, nonoverlapping and adjacent stays; test each date boundary independently.
- [ ] Compile with `mvnw.cmd clean compile` and test completed queries on disposable data.

Room assignment, occupancy, cross-hotel consistency, valid status transitions and availability validation belong to the service/association workflow. This repository alone cannot guarantee atomic reservation creation or concurrent booking safety.
