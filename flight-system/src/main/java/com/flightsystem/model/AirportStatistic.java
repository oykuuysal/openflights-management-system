package com.flightsystem.model;

public class AirportStatistic {

    private String airportCode;

    private Integer routeCount;

    public String getAirportCode() {
        return airportCode;
    }

    public void setAirportCode(
            String airportCode) {

        this.airportCode = airportCode;
    }

    public Integer getRouteCount() {
        return routeCount;
    }

    public void setRouteCount(
            Integer routeCount) {

        this.routeCount = routeCount;
    }
}