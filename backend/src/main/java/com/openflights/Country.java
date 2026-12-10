package com.openflights;

public record Country(
    Integer countryId,
    String countryName,
    String isoCode,
    String dafifCode,
    String description
) {}