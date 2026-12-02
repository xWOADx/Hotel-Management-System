# StatisticsRepository — SQL implementation guide

Fill only the five SQL strings in the Java repository. Use MySQL 8.4. Do not change parameter binding or result aliases. No completed SQL is provided.

## Shared definitions
- Hotel filter: nullable integer; NULL means all hotels. Every method binds it twice, first for the null test and second for the hotel comparison. A one-row parameter CTE can expose these two placeholders to all subqueries without repeating them.
- Occupied room: distinct operational room assigned to a CHECKED_IN reservation whose stay includes today (check-in <= today and checkout > today).
- Available room: operational room with no CONFIRMED or CHECKED_IN reservation overlapping today (same half-open date rule). Occupied and available are not necessarily complements because confirmed bookings can block availability.
- Active reservation: CONFIRMED or CHECKED_IN.
- Revenue: sum of recorded payments, attributed to hotel through reservation. Do not multiply payments by joining room assignments. No currency conversion.
- Use database CURRENT_DATE consistently. Return zero for empty sums and counts.

## 1. findDashboardStatistics(Integer hotelId)
Parameters: 1 hotelId (nullable), 2 hotelId (nullable). Return exactly one row.
Aliases: TotalHotels, TotalRooms, OperationalRooms, OccupiedRooms, AvailableRooms, TotalGuests, TotalEmployees, ActiveReservations, TodayCheckIns, TodayCheckOuts, TotalRevenue, MonthlyRevenue.
Steps:
1. Count hotels, rooms and operational rooms within scope.
2. Count occupied and available rooms using the shared definitions; use distinct IDs or correlated existence tests.
3. Count all guests globally when unfiltered; for a hotel count distinct guests with any reservation at that hotel.
4. Count employees and active reservations in scope.
5. Count today's expected arrivals (CONFIRMED with check-in today) and departures (CHECKED_IN with checkout today).
6. Sum all payments and payments in the current calendar month, independently of room assignments.
7. Combine scalar aggregates into one row; avoid fan-out joins.

## 2. findMonthlyRevenue(Integer hotelId)
Parameters: 1 hotelId, 2 hotelId. Return zero or more rows.
Aliases: RevenueYear (integer), RevenueMonth (integer 1–12), Revenue (decimal).
Join payment to reservation for hotel scope. Include current month and previous eleven calendar months, group by payment year and month, order chronologically. Java fills missing months with zero. Do not join reservation_room.

## 3. findReservationStatusCounts(Integer hotelId)
Parameters: 1 hotelId, 2 hotelId. Aliases: Status, RecordCount.
Group reservations by Status within scope; count records. Java fills absent enum statuses with zero.

## 4. findRoomStatusCounts(Integer hotelId)
Parameters: 1 hotelId, 2 hotelId. Aliases: Status, RecordCount.
Group rooms by OperationalStatus within scope; alias OperationalStatus as Status. Java fills absent enum statuses with zero.

## 5. findHotelStatistics(Integer hotelId)
Parameters: 1 hotelId, 2 hotelId. Aliases: HotelID, HotelName, TotalRooms, OperationalRooms, OccupiedRooms, ActiveReservations, TotalRevenue.
Return one row per hotel in scope, including hotels with no rooms, reservations or payments. Use independent aggregates or preaggregated joins to avoid multiplication. HotelName comes from hotel.Name. OccupiedRooms and revenue use shared definitions. Order by HotelName, HotelID.

## Tests
- Empty database: dashboard returns one row of zeros; lists may be empty.
- Two hotels: filter isolates the selected hotel; all-hotels totals are correct.
- Multiple rooms in one reservation: revenue counted once, distinct occupied rooms counted correctly.
- Cancelled/completed reservations do not block availability.
- Confirmed reservations can block availability without counting as occupied.
- Checkout today does not occupy the current night.
- Missing months and statuses are filled by Java.
- Hotel with no payments has zero revenue.
