# ReservationRoomRepository — SQL Implementation Guide

CSC380 · Hotel Management System · Phase 6.10

## 1. Team responsibilities
Fill only the eight `String sql = "";` placeholders in ReservationRoomRepository.java. JDBC binding, execution, mapping and exception handling are already implemented. Use `?` for values, without quotes. Preserve the exact parameter order below. Do not concatenate user input. No completed SQL solutions are provided.

## 2. Table structure

| Column | Type | Constraints |
|---|---|---|
| ReservationID | INT | PK component, FK to reservation, NOT NULL |
| RoomID | INT | PK component, FK to room, NOT NULL |
| NightlyRate | DECIMAL(10,2) | NOT NULL, greater than zero |

Table: `reservation_room`. The composite primary key is (ReservationID, RoomID). There is no generated ID.

## 3. SQL 1 — insert(ReservationRoom)
Operation: INSERT.

| Placeholder | Value |
|---:|---|
| 1 | ReservationID |
| 2 | RoomID |
| 3 | NightlyRate |

Steps: Insert all three attributes. Do not use an upsert or ignore duplicate keys. Expect one affected row on success. Invalid foreign keys, duplicate assignments and nonpositive rates must fail.

## 4. SQL 2 — findById(int, int)
Operation: SELECT.

| Placeholder | Value |
|---:|---|
| 1 | ReservationID |
| 2 | RoomID |

Steps: Retrieve the association matching both key components. Return all three columns using their original labels. Expect zero or one row.

## 5. SQL 3 — findAll()
Operation: SELECT. No placeholders.

Steps: Retrieve every association with all three columns. Do not filter by status. An empty table produces an empty result.

## 6. SQL 4 — findByReservationId(int)
Operation: SELECT.

| Placeholder | Value |
|---:|---|
| 1 | ReservationID |

Steps: Filter by the reservation ID. Return all three columns for every assigned room, including historical assignments. Do not limit to one row.

## 7. SQL 5 — findByRoomId(int)
Operation: SELECT.

| Placeholder | Value |
|---:|---|
| 1 | RoomID |

Steps: Filter by room ID. Return all three columns for every associated reservation, regardless of status.

## 8. SQL 6 — update(ReservationRoom)
Operation: UPDATE.

| Placeholder | Value |
|---:|---|
| 1 | New NightlyRate |
| 2 | ReservationID |
| 3 | RoomID |

Steps: Modify only NightlyRate. Identify the target using both primary key components. Expect at most one affected row. Do not change either ID.

## 9. SQL 7 — delete(int, int)
Operation: DELETE.

| Placeholder | Value |
|---:|---|
| 1 | ReservationID |
| 2 | RoomID |

Steps: Delete only the association matching both key components. Do not delete the parent room or reservation. Expect at most one affected row.

## 10. SQL 8 — hasConflict(int, int, LocalDate, LocalDate)
Operation: SELECT using reservation_room and reservation.

| Placeholder | Value |
|---:|---|
| 1 | RoomID |
| 2 | ReservationID to exclude |
| 3 | Requested check-out date |
| 4 | Requested check-in date |

Steps:
1. Associate junction rows with their reservation using ReservationID.
2. Restrict to the requested room.
3. Exclude the supplied reservation ID (use 0 for a new reservation without an ID).
4. Consider only CONFIRMED and CHECKED_IN statuses.
5. Detect overlap: existing check-in is strictly earlier than requested check-out, AND existing check-out is strictly later than requested check-in.
6. Return a row only when a conflict exists. Optionally limit to one row.

IMPORTANT: Java uses `rs.next()` to detect existence. Do not return an unconditional aggregate COUNT or EXISTS scalar row, because that would incorrectly report a conflict even when the value is zero.

## 11. ResultSet contract
SQL 2–5 must return labels ReservationID, RoomID, NightlyRate. SQL 8 only needs a row indicating a conflict. SQL 1, 6 and 7 use executeUpdate().

## 12. Testing checklist
- Insert a valid assignment; reject duplicate keys, nonexistent parents and invalid rates.
- Find a specific composite key; nonexistent keys return empty.
- Verify both relationship directions with multiple associations and no associations.
- Update a rate without modifying other assignments.
- Delete exactly one assignment; parent records remain.
- Conflict: existing stay Dec 10–13, requested Dec 12–14 => true.
- Adjacent stay Dec 13–15 => false (assuming no other conflicts).
- Same reservation excluded => false if no other conflict.
- CANCELLED and COMPLETED reservations do not block availability.
- Different rooms do not conflict.

## 13. Service-layer responsibilities
Validate hotel consistency, operational status, date ranges, and minimum room participation separately. Conflict checking and insertion are separate operations under auto-commit and do not guarantee concurrency safety. Do not introduce transaction management or extra SQL methods without coordinating with the team.
