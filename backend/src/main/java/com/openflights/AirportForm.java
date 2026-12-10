package com.openflights;

import java.math.BigDecimal;

public record AirportForm(
    Integer airportId,
    String airportName,
    String city,
    Integer countryId,
    String iataCode,
    String icaoCode,
    Double latitude,
    Double longitude,
    Integer altitude,
    BigDecimal timezoneOffset,
    String dst,
    String timezoneName,
    String airportType,
    String source
) {}