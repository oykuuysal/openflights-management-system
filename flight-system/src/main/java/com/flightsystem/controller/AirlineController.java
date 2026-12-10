package com.flightsystem.controller;

import com.flightsystem.model.Airline;
import com.flightsystem.service.AirlineService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AirlineController {

    private final AirlineService airlineService;

    public AirlineController(
            AirlineService airlineService) {

        this.airlineService = airlineService;
    }

    @GetMapping("/airlines")
    public List<Airline> getAllAirlines() {

        return airlineService.getAllAirlines();
    }

    @GetMapping("/airlines/country/{country}")
    public List<Airline> getAirlinesByCountry(
            @PathVariable String country) {

        return airlineService
                .getAirlinesByCountry(country);
    }
}