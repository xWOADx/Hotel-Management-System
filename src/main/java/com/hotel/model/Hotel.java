package com.hotel.model;

public record Hotel(
        int hotelId,
        String name,
        String country,
        String region,
        String city,
        String street,
        Integer starRating
) {
}