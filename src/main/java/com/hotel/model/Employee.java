package com.hotel.model;

public record Employee(
        int employeeId,
        int hotelId,
        String firstName,
        String lastName,
        String jobTitle,
        String phoneNumber,
        String idNumber,
        String email
) {
}