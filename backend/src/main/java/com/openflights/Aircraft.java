package com.openflights;

public record Aircraft(
    Integer aircraftId,
    String aircraftName,
    String iataCode,
    String icaoCode,
    String manufacturer,
    Integer passengerCapacity,
    String aircraftCategory,
    String description
) {}