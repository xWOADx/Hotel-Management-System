# PaymentRepository — SQL Implementation Guide

CSC380 | Hotel Management System | Phase 6.11

## 1. Objective
Complete only the six `String sql = "";` declarations in `PaymentRepository.java`. The JDBC code, parameter binding, generated keys and result mapping are already provided. Do not change parameter ordering or Java method signatures. Use MySQL prepared-statement placeholders (`?`), without quotes or Java concatenation.

## 2. Table reference

| Column | Type | Constraints |
|---|---|---|
| PaymentID | INT | Primary key, AUTO_INCREMENT |
| ReservationID | INT | NOT NULL, UNIQUE, foreign key to reservation |
| Amount | DECIMAL(10,2) | NOT NULL, greater than zero |
| PaymentDate | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP |
| PaymentMethod | ENUM | NOT NULL; CASH, CARD, BANK_TRANSFER |

Table name: `payment`.

## 3. SQL tasks

### SQL 1 — insert(Payment payment)
1. Write an INSERT targeting the payment table.
2. Specify the three supplied columns in the order below.
3. Omit PaymentID and PaymentDate so MySQL generates them.

| Placeholder | Value |
|---:|---|
| 1 | ReservationID |
| 2 | Amount |
| 3 | PaymentMethod |

Expected: one inserted row and a generated PaymentID. Duplicate reservation IDs, nonexistent reservations and invalid amounts must be rejected by the database.

### SQL 2 — findById(int paymentId)
1. Select all payment attributes.
2. Restrict the result by PaymentID using equality.

| Placeholder | Value |
|---:|---|
| 1 | PaymentID |

Expected: zero or one row.

### SQL 3 — findAll()
1. Select all payment attributes from payment.
2. Do not restrict the rows.
3. Optionally order by PaymentID for predictable display.

Placeholders: none. Expected: zero or more rows.

### SQL 4 — findByReservationId(int reservationId)
1. Select all payment attributes.
2. Restrict the result by ReservationID using equality.

| Placeholder | Value |
|---:|---|
| 1 | ReservationID |

Expected: zero or one row, because ReservationID is UNIQUE. This implements the Reservation-to-Payment relationship and exact reservation ID search.

### SQL 5 — update(Payment payment)
1. Update the three supplied non-key attributes.
2. Preserve PaymentDate and PaymentID.
3. Restrict the update to the supplied PaymentID.

| Placeholder | Value |
|---:|---|
| 1 | ReservationID |
| 2 | Amount |
| 3 | PaymentMethod |
| 4 | PaymentID |

Expected: at most one matched row. The Java method returns true if the driver reports a positive update count. A changed reservation ID must refer to an existing reservation without another payment.

### SQL 6 — delete(int paymentId)
1. Delete from payment.
2. Restrict the deletion by PaymentID using equality.
3. Do not delete the reservation or other related records.

| Placeholder | Value |
|---:|---|
| 1 | PaymentID |

Expected: zero or one deleted row.

## 4. Result mapping contract
All SELECT statements must return column labels `PaymentID`, `ReservationID`, `Amount`, `PaymentDate`, `PaymentMethod`. Preserve the exact ENUM values. Do not return only a count or a subset of columns.

## 5. Testing checklist
Use a test database and existing reservation IDs; clean up only test records afterward.

- [ ] Insert a valid payment and verify its generated ID and timestamp.
- [ ] Retrieve it by payment ID and reservation ID.
- [ ] Verify an unpaid reservation returns no row.
- [ ] Verify findAll returns every payment.
- [ ] Update amount and payment method; verify the original timestamp remains unchanged.
- [ ] Verify duplicate payment for one reservation is rejected.
- [ ] Verify nonexistent reservation and nonpositive amount are rejected.
- [ ] Delete the payment; verify its reservation remains.
- [ ] Verify nonexistent payment ID retrieval and deletion behave correctly.
- [ ] Compile with `mvnw.cmd clean compile` and test through JDBC.

## 6. Submission
Complete all six SQL strings, preserving placeholder counts (3, 1, 0, 1, 4, 1). Send the completed repository for review. This guide intentionally contains no completed SQL solutions.
