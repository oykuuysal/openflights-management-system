package com.flightsystem.service;

import com.flightsystem.model.Airport;
import com.flightsystem.repository.AirportRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AirportService {

    private final AirportRepository airportRepository;

    public AirportService(
            AirportRepository airportRepository) {

        this.airportRepository = airportRepository;
    }

    public List<Airport> getAllAirports() {

        return airportRepository.findAll();
    }

    public List<Airport> getAirportsByCountry(
            String country) {

        return airportRepository
                .findByCountry(country);
    }
    public List<String>
    getDestinationsByAirport(
        String airportCode) {

    return airportRepository
            .findDestinationsByAirport(
                    airportCode);
     }
}