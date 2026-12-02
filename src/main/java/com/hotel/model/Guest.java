package com.hotel.model;

public record Guest(
        int guestId,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String idNumber
) {
}