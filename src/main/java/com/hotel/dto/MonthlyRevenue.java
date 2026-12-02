package com.hotel.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * Represents recorded payment revenue for a calendar month.
 */
public record MonthlyRevenue(
        YearMonth month,
        BigDecimal revenue
) {
}