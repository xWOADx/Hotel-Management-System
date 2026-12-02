# Reservation details — SQL implementation guide

Implement the SQL string in ReservationRepository.findDetails(int reservationId). Do not change the JDBC code or DTO contract.

## Query requirements
- Start from reservation; join guest by GuestID and hotel by HotelID.
- Join reservation_room by ReservationID and room by RoomID. Use left joins for these two tables so an inconsistent reservation with no assignments is still visible.
- Left join payment by ReservationID, since payment is optional.
- Filter by the requested reservation ID using exactly one `?` parameter (position 1).
- Return one row per assigned room, ordered by RoomID. A reservation with no rooms should return one row with null room columns.
- Use the exact result labels below; alias ambiguous columns explicitly.

| Label | Source |
|---|---|
| ReservationID | reservation.ReservationID |
| GuestName | guest first and last names concatenated with a space |
| HotelName | hotel.Name |
| CheckInDate | reservation.CheckInDate |
| CheckOutDate | reservation.CheckOutDate |
| Status | reservation.Status |
| RoomID | room.RoomID |
| RoomNumber | room.RoomNumber |
| NightlyRate | reservation_room.NightlyRate |
| PaymentID | payment.PaymentID |
| PaymentAmount | payment.Amount |
| PaymentMethod | payment.PaymentMethod |

## Verification
1. Unknown reservation: zero rows.
2. Two assigned rooms, no payment: two rows, null payment columns.
3. Two assigned rooms, one payment: two rows with the same payment ID and amount. Do not sum repeated payment amounts.
4. One assigned room: one row with the agreed nightly rate, not the room type base price.
5. Reservation with no assignments (inconsistent data): one row with null room columns.

The team writes the SQL; this guide intentionally does not provide the completed statement.
