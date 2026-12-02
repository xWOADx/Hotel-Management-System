# RoomRepository — SQL Implementation Guide

CSC380 Hotel Management System | Phase 6.7

## General instructions

Fill only the nine `String sql = "";` declarations identified by TODO SQL 1–9. Java/JDBC code is already provided. Use unquoted `?` placeholders in the exact order below. Do not concatenate values or change parameter binding. All SELECT methods must return RoomID, HotelID, RoomNumber, Floor, RoomTypeID, OperationalStatus with these column labels. Use table `room`; return each room once. No completed SQL solutions are provided.

## SQL 1 — insert(Room room)

Insert one room, omitting the auto-generated RoomID. The JDBC code retrieves the generated key.

| Position | Value |
|---|---|
| 1 | HotelID |
| 2 | RoomNumber |
| 3 | Floor |
| 4 | RoomTypeID |
| 5 | OperationalStatus |

Respect unique (HotelID, RoomNumber) and the composite foreign key (HotelID, RoomTypeID). Test a valid insertion, duplicate room number within a hotel, and a room type from another hotel.

## SQL 2 — findById(int roomId)

Retrieve the complete room matching its primary key. One placeholder: RoomID. Expect zero or one row. Test existing and nonexistent IDs.

## SQL 3 — findAll()

Retrieve all room records. Zero placeholders. Test populated and empty tables.

## SQL 4 — findByHotelId(int hotelId)

Retrieve every room belonging to the supplied hotel, regardless of status. One placeholder: HotelID. Test a hotel with multiple rooms and one with none. Supports the Hotel → Room relationship.

## SQL 5 — findByRoomTypeId(int roomTypeId)

Retrieve every room associated with the supplied room type. One placeholder: RoomTypeID. Test multiple rooms of the same type and an unused type. Supports the RoomType → Room relationship.

## SQL 6 — update(Room room)

Update all non-key attributes of the room identified by RoomID. Do not modify RoomID.

| Position | Value |
|---|---|
| 1 | HotelID |
| 2 | RoomNumber |
| 3 | Floor |
| 4 | RoomTypeID |
| 5 | OperationalStatus |
| 6 | RoomID (WHERE condition) |

Test a valid update, nonexistent ID, duplicate room number and mismatched hotel/type. Service-level checks must also prevent inconsistent existing reservation associations when changing hotel.

## SQL 7 — delete(int roomId)

Delete only the room identified by RoomID. One placeholder: RoomID. Do not delete related reservation_room records automatically. Test an unreferenced room, a referenced room (foreign key rejection), and a nonexistent ID.

## SQL 8 — search(Integer hotelId, String roomNumber, Integer roomTypeId, OperationalStatus status)

Combine all filters using AND. Nullable filters require two placeholders each: first checks whether the filter is NULL, second compares the column to the supplied value. RoomNumber uses LIKE; Java already adds surrounding percent wildcards. Empty room number search matches all room numbers.

| Position | Value | Purpose |
|---|---|---|
| 1 | HotelID | NULL check |
| 2 | HotelID | Equality comparison |
| 3 | RoomNumber pattern | LIKE comparison |
| 4 | RoomTypeID | NULL check |
| 5 | RoomTypeID | Equality comparison |
| 6 | OperationalStatus | NULL check |
| 7 | OperationalStatus | Equality comparison |

Test each filter independently, combined filters, all filters disabled, and no matches. Parenthesize each optional filter before combining with AND.

## SQL 9 — findAvailableRooms(int hotelId, LocalDate checkInDate, LocalDate checkOutDate)

Retrieve operational rooms of the specified hotel with no overlapping active reservation. Use `room`, `reservation_room`, and `reservation`. A correlated NOT EXISTS is a suitable approach. Correlate the association to the candidate room ID, and join the association to its reservation ID. Only CONFIRMED and CHECKED_IN reservations block availability. Exclude a candidate if any such reservation overlaps the requested half-open interval [check-in, check-out). Existing check-in must be earlier than requested check-out AND existing check-out must be later than requested check-in for an overlap. Do not exclude a room merely because it has a historical or cancelled reservation.

| Position | Value |
|---|---|
| 1 | HotelID |
| 2 | Requested checkOutDate |
| 3 | Requested checkInDate |

Use the status literals directly, not extra placeholders. Return complete room columns without duplicates. Service layer validates non-null dates and check-out after check-in.

### Availability test cases

Requested stay: December 10–13. Assume same hotel and operational room unless otherwise specified.

| Existing stay / condition | Expected available? |
|---|---|
| No reservation | Yes |
| Dec 8–10, confirmed | Yes |
| Dec 13–15, confirmed | Yes |
| Dec 9–11, confirmed | No |
| Dec 11–12, confirmed | No |
| Dec 9–15, checked in | No |
| Dec 10–13, cancelled | Yes |
| Dec 10–13, completed | Yes |
| Maintenance or out of service | No |
| Different hotel | No |

Availability is a snapshot, not a concurrency guarantee. Editing existing reservations requires validation that excludes the reservation being edited; this method is for general availability/new assignments.

## Completion checklist

- [ ] All nine SQL strings completed.
- [ ] Placeholder counts and order verified.
- [ ] SELECT column labels verified.
- [ ] CRUD, relationship retrieval, filters and availability tested against MySQL.
- [ ] Submit SQL for integration review.
