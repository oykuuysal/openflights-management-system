package com.flightsystem.controller;

import com.flightsystem.model.PathResponse;
import com.flightsystem.model.Route;
import com.flightsystem.service.RouteGraphService;
import com.flightsystem.service.RouteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RouteController {

    private final RouteService routeService;
    private final RouteGraphService routeGraphService;

    public RouteController(
            RouteService routeService,
            RouteGraphService routeGraphService) {

        this.routeService = routeService;
        this.routeGraphService = routeGraphService;
    }

    @GetMapping("/routes")
    public List<Route> getAllRoutes() {

        return routeService.getAllRoutes();
    }

    @GetMapping("/routes/search")
    public List<Route> searchRoutes(

            @RequestParam String source,

            @RequestParam String destination) {

        return routeService.searchRoutes(
                source,
                destination);
    }

    @GetMapping("/routes/shortest")
    public PathResponse shortestPath(

            @RequestParam String source,

            @RequestParam String destination) {

        return routeGraphService
                .findShortestPath(
                        source,
                        destination);
    }
}