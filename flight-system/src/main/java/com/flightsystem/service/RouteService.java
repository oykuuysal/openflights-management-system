
package com.flightsystem.service;

import com.flightsystem.model.Route;
import com.flightsystem.repository.RouteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RouteService {

    private final RouteRepository routeRepository;

    public RouteService(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }

    public List<Route> getAllRoutes() {

        return routeRepository.findAll();
    }

    public List<Route> searchRoutes(
            String source,
            String destination) {

        return routeRepository
                .findBySourceAndDestination(
                        source,
                        destination);
    }
    
}