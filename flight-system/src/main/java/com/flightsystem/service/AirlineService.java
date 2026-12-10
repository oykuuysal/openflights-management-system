package com.flightsystem.service;

import com.flightsystem.model.Airline;
import com.flightsystem.repository.AirlineRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AirlineService {

    private final AirlineRepository airlineRepository;

    public AirlineService(AirlineRepository airlineRepository) {
        this.airlineRepository = airlineRepository;
    }

    public List<Airline> getAllAirlines() {
        return airlineRepository.findAll();
    }

    public List<Airline> getAirlinesByCountry(
            String country) {

        return airlineRepository
                .findByCountry(country);
    }
}