package com.flightsystem.controller;

import com.flightsystem.service.RouteImportService;
import com.flightsystem.service.AirportImportService;
import com.flightsystem.service.AirlineImportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ImportController {

    private final RouteImportService routeImportService;
    private final AirportImportService airportImportService;
    private final AirlineImportService airlineImportService;

    public ImportController(
            RouteImportService routeImportService,
            AirportImportService airportImportService,
            AirlineImportService airlineImportService) {

        this.routeImportService = routeImportService;
        this.airportImportService = airportImportService;
        this.airlineImportService = airlineImportService;
    }

    @GetMapping("/import/airports")
    public String importAirports() throws Exception {

        airportImportService.importAirports();

        return "Airports imported";
    }

    @GetMapping("/import/airlines")
    public String importAirlines() throws Exception {

        airlineImportService.importAirlines();

        return "Airlines imported";
    }

    @GetMapping("/import/routes")
    public String importRoutes() throws Exception {

        routeImportService.importRoutes();

        return "Routes imported";
    }
}