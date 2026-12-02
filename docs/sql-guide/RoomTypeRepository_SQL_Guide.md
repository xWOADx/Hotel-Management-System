# RoomTypeRepository — SQL Implementation Guide

CSC380 | Hotel Management System | Phase 6.6

## Objective
Complete only the seven empty SQL strings in `RoomTypeRepository.java`. The Java/JDBC implementation is already supplied. Do not change parameter binding order, method signatures, or result mapping. Use MySQL prepared-statement placeholders (`?`) without quotation marks. Do not concatenate input values into SQL.

## Table reference

| Column | MySQL type | Constraints |
|---|---|---|
| RoomTypeID | INT | PK, AUTO_INCREMENT |
| HotelID | INT | NOT NULL, FK to hotel |
| TypeName | VARCHAR(100) | NOT NULL |
| Description | VARCHAR(255) | Nullable |
| MaxOccupancy | TINYINT UNSIGNED | NOT NULL, greater than zero |
| BasePrice | DECIMAL(10,2) | NOT NULL, greater than zero |

The table is `room_type`. The pairs (HotelID, TypeName) and (HotelID, RoomTypeID) are unique. Rooms reference the latter pair.

## SQL 1 — insert(RoomType roomType)
1. Write an INSERT into room_type.
2. Specify the five non-key columns in the exact order below.
3. Supply five placeholders. Omit RoomTypeID so MySQL generates it.
4. The JDBC code retrieves the generated key.

| Position | Value |
|---|---|
| 1 | HotelID |
| 2 | TypeName |
| 3 | Description |
| 4 | MaxOccupancy |
| 5 | BasePrice |

Expected: one inserted row and a generated ID. Description may be SQL NULL.

## SQL 2 — findById(int roomTypeId)
1. Select all six room type columns.
2. Filter by RoomTypeID using one placeholder.
3. Return zero or one row.

Parameter 1: RoomTypeID.

## SQL 3 — findAll()
1. Select all six columns from room_type.
2. Do not filter rows.
3. Optionally order by RoomTypeID for consistent display.

Parameters: none. Expected: zero or more rows.

## SQL 4 — findByHotelId(int hotelId)
1. Select all six columns from room_type.
2. Filter by HotelID using one placeholder.
3. Return every room type associated with that hotel, not just one.

Parameter 1: HotelID. This supports the mandatory Hotel → RoomType 1:N display.

## SQL 5 — update(RoomType roomType)
1. Update room_type, setting the five non-primary-key columns in the specified order.
2. Restrict the update to the supplied RoomTypeID.
3. Do not change RoomTypeID.

| Position | Value |
|---|---|
| 1 | HotelID |
| 2 | TypeName |
| 3 | Description |
| 4 | MaxOccupancy |
| 5 | BasePrice |
| 6 | RoomTypeID |

Expected: at most one matching row. Changing HotelID can be rejected if rooms reference the existing composite key. Do not bypass foreign key constraints.

## SQL 6 — delete(int roomTypeId)
1. Delete from room_type.
2. Restrict deletion to the supplied RoomTypeID.
3. Do not delete dependent rooms automatically.

Parameter 1: RoomTypeID. Expected: at most one deleted row. A referenced room type should produce a foreign key error.

## SQL 7 — search(Integer hotelId, String typeName)
1. Select all six room type columns.
2. Make the hotel filter optional: use a null test on the first placeholder OR a HotelID equality test using the second placeholder. Group these two conditions with parentheses.
3. Combine that group with the TypeName LIKE condition using AND and the third placeholder.
4. Do not add wildcard characters in SQL: Java already supplies the pattern.

| Position | Value |
|---|---|
| 1 | HotelID for null test |
| 2 | HotelID for equality test |
| 3 | TypeName pattern |

Expected: all matching rows. A null hotel ID means all hotels; an empty type name produces the pattern `%%` and matches all type names. SQL LIKE wildcards in user input retain their normal meaning.

## Required SELECT result labels
All four SELECT methods must return these exact labels (use aliases if necessary): RoomTypeID, HotelID, TypeName, Description, MaxOccupancy, BasePrice. No additional columns are required.

## Testing checklist
- [ ] Insert a valid room type and verify generated ID.
- [ ] Insert with a null Description.
- [ ] Reject duplicate TypeName within the same hotel; allow the same name in a different hotel.
- [ ] Reject nonexistent HotelID, zero occupancy and nonpositive price.
- [ ] Find existing and nonexistent IDs.
- [ ] Retrieve all rows and all rows for one hotel; verify empty results.
- [ ] Update an existing row and verify values; test nonexistent ID.
- [ ] Delete an unreferenced room type; verify referenced deletion fails.
- [ ] Search with hotel only, name only, both filters and neither filter.
- [ ] Compile with `mvnw.cmd clean compile` and test against the local database after filling all SQL strings.

## Submission
Commit the completed SQL strings in RoomTypeRepository.java. Keep the JDBC implementation unchanged. Report any query or constraint errors for review. This guide intentionally contains no completed SQL solutions.
