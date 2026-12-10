package com.flightsystem.repository;

import com.flightsystem.model.AirlineStatistic;
import com.flightsystem.model.AirportStatistic;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class StatisticsRepository {

    private final JdbcTemplate jdbcTemplate;

    public StatisticsRepository(
            JdbcTemplate jdbcTemplate) {

        this.jdbcTemplate = jdbcTemplate;
    }

    public List<AirlineStatistic> getTopAirlines() {

        String sql = """
                SELECT airline_code,
                       COUNT(*) AS route_count
                FROM route
                GROUP BY airline_code
                ORDER BY route_count DESC
                LIMIT 20
                """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {

                    AirlineStatistic stat =
                            new AirlineStatistic();

                    stat.setAirlineCode(
                            rs.getString("airline_code"));

                    stat.setRouteCount(
                            rs.getInt("route_count"));

                    return stat;
                });
    }
    public List<AirportStatistic>
    getTopAirports() {

    String sql = """
            SELECT source_airport_code,
                   COUNT(*) AS route_count
            FROM route
            GROUP BY source_airport_code
            ORDER BY route_count DESC
            LIMIT 20
            """;

    return jdbcTemplate.query(
            sql,
            (rs, rowNum) -> {

                AirportStatistic stat =
                        new AirportStatistic();

                stat.setAirportCode(
                        rs.getString(
                                "source_airport_code"));

                stat.setRouteCount(
                        rs.getInt(
                                "route_count"));

                return stat;
            });
        }
}
