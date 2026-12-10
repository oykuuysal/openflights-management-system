package com.openflights;

public record User(
        Integer userId,
        String firstName,
        String lastName,
        String username,
        String email,
        String role,
        Integer countryId,
        String countryName,
        Boolean isActive
) {}