package com.flightsystem.controller;

import com.flightsystem.model.AirlineStatistic;
import com.flightsystem.model.AirportStatistic;
import com.flightsystem.service.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class StatisticsController {

    private final StatisticsService
            statisticsService;

    public StatisticsController(
            StatisticsService statisticsService) {

        this.statisticsService =
                statisticsService;
    }

    @GetMapping("/statistics/top-airlines")
    public List<AirlineStatistic>
    getTopAirlines() {

        return statisticsService
                .getTopAirlines();
    }
    @GetMapping("/statistics/top-airports")
    public List<AirportStatistic>
    getTopAirports() {

      return statisticsService
            .getTopAirports();
    }
}