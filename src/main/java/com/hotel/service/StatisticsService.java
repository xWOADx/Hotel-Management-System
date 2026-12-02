package com.hotel.service;

import com.hotel.dto.*;
import com.hotel.model.OperationalStatus;
import com.hotel.model.ReservationStatus;
import com.hotel.repository.StatisticsRepository;
import com.hotel.util.ValidationUtils;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides operational and financial statistics for the dashboard.
 */
public final class StatisticsService {

    private final StatisticsRepository statisticsRepository;

    /**
     * Constructs the statistics service.
     *
     * @param statisticsRepository the statistics repository
     */
    public StatisticsService(
            StatisticsRepository statisticsRepository) {

        this.statisticsRepository = statisticsRepository;
    }

    /**
     * Retrieves the primary dashboard statistics.
     *
     * @param hotelId the optional hotel filter
     * @return the dashboard statistics
     */
    public DashboardStatistics getDashboardStatistics(
            Integer hotelId) {

        validateHotelFilter(hotelId);

        return statisticsRepository
                .findDashboardStatistics(hotelId);
    }

    /**
     * Retrieves revenue for twelve calendar months,
     * including months without recorded payments.
     *
     * @param hotelId the optional hotel filter
     * @return twelve monthly revenue records
     */
    public List<MonthlyRevenue> getMonthlyRevenue(
            Integer hotelId) {

        validateHotelFilter(hotelId);

        List<MonthlyRevenue> records =
                statisticsRepository.findMonthlyRevenue(hotelId);

        Map<YearMonth, BigDecimal> revenueMap = new HashMap<>();

        for (MonthlyRevenue record : records) {

            revenueMap.put(record.month(), record.revenue());
        }

        List<MonthlyRevenue> result = new ArrayList<>();

        YearMonth currentMonth = YearMonth.now();

        for (int i = 11; i >= 0; i--) {

            YearMonth month = currentMonth.minusMonths(i);

            result.add(new MonthlyRevenue(
                    month,
                    revenueMap.getOrDefault(
                            month, BigDecimal.ZERO)
            ));
        }

        return result;
    }

    /**
     * Retrieves reservation status counts, including empty statuses.
     *
     * @param hotelId the optional hotel filter
     * @return the complete reservation status distribution
     */
    public List<StatusCount> getReservationStatusCounts(
            Integer hotelId) {

        validateHotelFilter(hotelId);

        return completeStatusCounts(
                statisticsRepository
                        .findReservationStatusCounts(hotelId),
                ReservationStatus.values()
        );
    }

    /**
     * Retrieves room status counts, including empty statuses.
     *
     * @param hotelId the optional hotel filter
     * @return the complete room status distribution
     */
    public List<StatusCount> getRoomStatusCounts(
            Integer hotelId) {

        validateHotelFilter(hotelId);

        return completeStatusCounts(
                statisticsRepository
                        .findRoomStatusCounts(hotelId),
                OperationalStatus.values()
        );
    }

    /**
     * Retrieves statistics for individual hotels.
     *
     * @param hotelId the optional hotel filter
     * @return the hotel statistics records
     */
    public List<HotelStatistics> getHotelStatistics(
            Integer hotelId) {

        validateHotelFilter(hotelId);

        return statisticsRepository
                .findHotelStatistics(hotelId);
    }

    /**
     * Completes a status distribution with zero-count statuses.
     *
     * @param records the retrieved status counts
     * @param statuses the supported enumeration values
     * @return the complete status distribution
     */
    private List<StatusCount> completeStatusCounts(
            List<StatusCount> records,
            Enum<?>[] statuses) {

        Map<String, Long> countMap = new HashMap<>();

        for (StatusCount record : records) {

            countMap.put(record.status(), record.count());
        }

        List<StatusCount> result = new ArrayList<>();

        for (Enum<?> status : statuses) {

            result.add(new StatusCount(
                    status.name(),
                    countMap.getOrDefault(status.name(), 0L)
            ));
        }

        return result;
    }

    /**
     * Validates an optional hotel filter.
     *
     * @param hotelId the optional hotel ID
     */
    private void validateHotelFilter(Integer hotelId) {

        if (hotelId != null) {

            ValidationUtils.requirePositiveId(
                    hotelId, "Hotel ID");
        }
    }
}