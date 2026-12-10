package com.openflights;

public record Airline(
    Integer airlineId,
    String airlineName,
    String alias,
    String iataCode,
    String icaoCode,
    String callsign,
    Integer countryId,
    String countryName,
    String active
) {}