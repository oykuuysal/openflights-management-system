package com.openflights;

import java.time.LocalDate;

public record FavoriteRoute(
    Integer favoriteId,
    Integer userId,
    String username,
    Integer routeId,
    String airlineName,
    String sourceAirportCode,
    String destinationAirportCode,
    String favoriteName,
    String notes,
    Integer priority,
    String travelPurpose,
    LocalDate plannedTravelDate
) {}