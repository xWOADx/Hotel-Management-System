package com.hotel.dto;

/**
 * Represents the number of records belonging to a status.
 */
public record StatusCount(
        String status,
        long count
) {
}