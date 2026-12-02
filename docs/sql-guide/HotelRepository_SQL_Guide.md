# HotelRepository — SQL Implementation Guide

**Project:** CSC380 Hotel Management System  
**Target:** `src/main/java/com/hotel/repository/HotelRepository.java`  
**Database:** MySQL — `hotelmanagement`

## 1. General instructions

Replace only the six empty `String sql = "";` values identified by TODO comments. Do not modify the JDBC code, method signatures or parameter binding order. Use `?` for each parameter, without quotation marks. Do not concatenate Java variables into SQL. The SQL statements are intentionally not supplied in this guide.

## 2. SQL 1 — `insert(Hotel hotel)`

**Objective:** Insert one hotel into `hotel`.

| Position | Column |
|---|---|
| 1 | Name |
| 2 | Country |
| 3 | Region |
| 4 | City |
| 5 | Street |
| 6 | StarRating |

**Steps:**
1. Use an INSERT statement with an explicit column list in the order above.
2. Supply six placeholders in the corresponding order.
3. Omit HotelID because it is AUTO_INCREMENT.

**Expected result:** One inserted row; JDBC retrieves the generated HotelID. StarRating may be NULL or an integer from 1 to 5. All other supplied columns are required.

## 3. SQL 2 — `findById(int hotelId)`

**Objective:** Retrieve a hotel by its primary key.

| Position | Column |
|---|---|
| 1 | HotelID |

**Steps:** Select all hotel attributes and restrict the result to the supplied HotelID.

**Expected result:** Zero or one row. Java returns an empty Optional when no row exists.

## 4. SQL 3 — `findAll()`

**Objective:** Retrieve all hotel records.

**Placeholders:** None.

**Steps:** Select all hotel attributes without filtering. Ordering by HotelID is optional.

**Expected result:** Zero or more rows.

## 5. SQL 4 — `update(Hotel hotel)`

**Objective:** Update the non-key attributes of one existing hotel.

| Position | Column |
|---|---|
| 1 | Name |
| 2 | Country |
| 3 | Region |
| 4 | City |
| 5 | Street |
| 6 | StarRating |
| 7 | HotelID |

**Steps:**
1. Assign the six non-key attributes in the specified order.
2. Restrict the update using HotelID as the seventh parameter.
3. Do not modify the primary key.

**Expected result:** At most one affected row. Java returns true when the reported update count is positive. The count for unchanged values can depend on connector settings.

## 6. SQL 5 — `delete(int hotelId)`

**Objective:** Delete one hotel by its primary key.

| Position | Column |
|---|---|
| 1 | HotelID |

**Steps:** Delete from `hotel` with a primary-key condition. Never omit the condition.

**Expected result:** One deleted row if successful, zero if absent. Existing dependent records may prevent deletion through foreign key constraints. Do not disable constraints or delete dependent rows automatically.

## 7. SQL 6 — `search(String name, String city)`

**Objective:** Retrieve hotels matching both optional text filters.

| Position | Meaning |
|---|---|
| 1 | Name pattern |
| 2 | City pattern |

**Steps:**
1. Select all hotel attributes.
2. Apply LIKE to Name and City, joining the conditions with AND.
3. Use exactly two placeholders. Java already surrounds each term with `%`.

**Expected result:** Zero or more matching rows. An empty input produces `%%`, which matches any non-null value. Both columns are NOT NULL. Supply non-null Java search strings. Case sensitivity follows the database collation; `%` and `_` in user input act as LIKE wildcards.

## 8. Required result columns

SQL 2, 3 and 6 must expose the following column labels for `mapRow()`:

| Column | Java type |
|---|---|
| HotelID | int |
| Name | String |
| Country | String |
| Region | String |
| City | String |
| Street | String |
| StarRating | Integer (nullable) |

## 9. Relationship queries

Hotel-related rooms, room types, employees, reservations and phone numbers are retrieved through the respective child repositories. Do not duplicate those queries here. The service/UI will coordinate their display.

## 10. Testing checklist

Use disposable test records, not shared production-like data.

- [ ] Insert a hotel and verify its generated ID.
- [ ] Insert a hotel with NULL StarRating; verify retrieval preserves NULL.
- [ ] Confirm invalid StarRating is rejected.
- [ ] Retrieve an existing and a nonexistent ID.
- [ ] Retrieve all hotels.
- [ ] Update one hotel and verify other hotels remain unchanged.
- [ ] Search by name only, city only, both, neither and a nonmatching term.
- [ ] Delete an unreferenced hotel and verify it is absent.
- [ ] Verify deletion of a referenced hotel is rejected.
- [ ] Compile using `mvnw.cmd clean compile`.
- [ ] Submit the completed SQL strings for review.

Compilation alone does not validate SQL. Execute each method against MySQL to verify behavior. These are repository-level tests; the service layer will enforce workflow rules such as a hotel having at least one phone number.
