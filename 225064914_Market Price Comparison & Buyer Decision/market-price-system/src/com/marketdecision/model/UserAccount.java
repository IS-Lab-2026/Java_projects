package com.marketdecision.model;

public record UserAccount(
        String id,
        String fullName,
        String email,
        String role,
        String zoneId,
        Double lat,
        Double lng
) {}