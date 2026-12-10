package com.flightsystem.service;

import com.flightsystem.model.AirlineStatistic;
import com.flightsystem.model.AirportStatistic;
import com.flightsystem.repository.StatisticsRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatisticsService {

    private final StatisticsRepository
            statisticsRepository;

    public StatisticsService(
            StatisticsRepository statisticsRepository) {

        this.statisticsRepository =
                statisticsRepository;
    }

    public List<AirlineStatistic>
    getTopAirlines() {

        return statisticsRepository
                .getTopAirlines();
    }
    public List<AirportStatistic>
        getTopAirports() {

        return statisticsRepository
            .getTopAirports();
        }
}