package com.flightsystem.controller;

import com.flightsystem.model.Airport;
import com.flightsystem.service.AirportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AirportController {

    private final AirportService airportService;

    public AirportController(
            AirportService airportService) {

        this.airportService = airportService;
    }

    @GetMapping("/airports")
    public List<Airport> getAllAirports() {

        return airportService.getAllAirports();
    }
    
    @GetMapping("/airports/country/{country}")
    public List<Airport> getAirportsByCountry(
        @PathVariable String country) {

        return airportService
            .getAirportsByCountry(country);
    }
    @GetMapping("/airports/{airportCode}/destinations")
    public List<String> getDestinationsByAirport(
        @PathVariable String airportCode) {

    return airportService
            .getDestinationsByAirport(
                    airportCode);
    }
}