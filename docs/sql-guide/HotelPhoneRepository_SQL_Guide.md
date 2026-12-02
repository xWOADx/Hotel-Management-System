# HotelPhoneRepository — SQL Implementation Guide

**Project:** CSC380 Hotel Management System  
**Database:** MySQL — hotelmanagement  
**Java file:** `src/main/java/com/hotel/repository/HotelPhoneRepository.java`

## 1. Objective

Complete the six SQL strings marked TODO: SQL 1–6. All JDBC connections, parameter bindings, execution, result mapping and exception handling are already implemented. Do not change Java signatures or parameter binding order. No completed SQL solutions are provided here.

## 2. Table structure

| Column | SQL type | Constraints |
|---|---|---|
| HotelID | INT | NOT NULL, FK to hotel.HotelID |
| PhoneNumber | VARCHAR(20) | NOT NULL |

Table: `hotel_phone`. Composite primary key: `(HotelID, PhoneNumber)`. Neither column is auto-generated. The same phone number can occur under different hotels, but the same pair cannot occur twice.

## 3. General instructions

1. Locate the corresponding TODO in the repository.
2. Write a single SQL statement in the empty Java string.
3. Use unquoted `?` placeholders for dynamic values, in the exact order below.
4. Do not add placeholders or concatenate Java variables into SQL.
5. Ensure every SELECT returns columns labeled `HotelID` and `PhoneNumber`.
6. Test against disposable data in the local database before committing.

## 4. SQL 1 — insert(HotelPhone hotelPhone)

**Statement type:** INSERT

Insert one record containing the hotel ID and phone number. Explicitly specify both columns. The hotel must already exist. Do not request generated keys or suppress duplicate-key errors.

| Position | Value | JDBC binding |
|---|---|---|
| 1 | HotelID | setInt |
| 2 | PhoneNumber | setString |

**Expected result:** one affected row on success; Java returns true. Duplicate pairs and nonexistent hotels must cause constraint errors.

## 5. SQL 2 — findById(int hotelId, String phoneNumber)

**Statement type:** SELECT

Retrieve the record matching both components of the composite primary key. Use equality predicates combined with AND.

| Position | Value |
|---|---|
| 1 | HotelID |
| 2 | PhoneNumber |

**Expected result:** zero or one row. Return both columns. Java returns an empty Optional when no row matches.

## 6. SQL 3 — findAll()

**Statement type:** SELECT

Retrieve every record from hotel_phone. Return both columns without filtering. Ordering by hotel ID and phone number is optional.

**Placeholders:** 0.  
**Expected result:** zero or more rows, mapped to a List<HotelPhone>.

## 7. SQL 4 — findByHotelId(int hotelId)

**Statement type:** SELECT

Retrieve every phone record belonging to the specified hotel. Filter by HotelID only; do not limit the result to one row. This implements the required one-to-many display operation.

| Position | Value |
|---|---|
| 1 | HotelID |

**Expected result:** zero or more rows, returning both columns. No matches produce an empty list.

## 8. SQL 5 — update(int hotelId, String oldPhoneNumber, String newPhoneNumber)

**Statement type:** UPDATE

Change only PhoneNumber. Identify the original record using both HotelID and the old PhoneNumber. Do not change HotelID. The new pair must not conflict with another existing record.

| Position | Value | Purpose |
|---|---|---|
| 1 | New phone number | New column value |
| 2 | HotelID | Identify original record |
| 3 | Old phone number | Identify original record |

**Expected result:** at most one affected row. Java returns true if the JDBC update count is positive. An unchanged value may have different affected-row behavior depending on driver configuration.

## 9. SQL 6 — delete(int hotelId, String phoneNumber)

**Statement type:** DELETE

Delete exactly the record identified by both key components. Never filter only by HotelID or only by PhoneNumber.

| Position | Value |
|---|---|
| 1 | HotelID |
| 2 | PhoneNumber |

**Expected result:** one affected row if found; zero otherwise. The service layer will separately enforce the minimum-one-phone rule; this repository does not enforce it.

## 10. Testing checklist

Use two existing test hotels A and B, with disposable phone numbers.

- [ ] Insert two different phone numbers for hotel A.
- [ ] Insert one of those numbers for hotel B; it should succeed.
- [ ] Insert a duplicate pair; it should fail.
- [ ] Insert a phone for a nonexistent hotel; it should fail.
- [ ] Find an existing pair and a nonexistent pair.
- [ ] Verify findAll returns all test records.
- [ ] Verify findByHotelId returns both records for A and excludes B's record.
- [ ] Update one phone for A; verify B's record remains unchanged.
- [ ] Attempt an update that creates a duplicate pair; it should fail.
- [ ] Delete a specific pair; verify other records remain unchanged.
- [ ] Delete a nonexistent pair; expect false.
- [ ] Clean up only disposable test data.
- [ ] Run `mvnw.cmd clean compile` from the project root.

Compilation alone does not validate SQL. Runtime testing against MySQL is required.
