package com.openflights;

public record Route(
    Integer routeId,
    Integer airlineId,
    String airlineName,
    Integer sourceAirportId,
    String sourceAirportName,
    Integer destinationAirportId,
    String destinationAirportName,
    String airlineCode,
    String sourceAirportCode,
    String destinationAirportCode,
    String codeshare,
    Integer stops,
    String equipment
) {}