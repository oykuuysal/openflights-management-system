package com.openflights;

public record Airport(
    int airportId,
    String airportName,
    String city,
    String countryName,
    String iataCode,
    String icaoCode
) {}