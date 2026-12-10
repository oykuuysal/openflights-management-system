package com.flightsystem.repository;

import com.flightsystem.model.Route;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class RouteRepository {

    private final JdbcTemplate jdbcTemplate;

    public RouteRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Route> findAll() {

        String sql = """
                SELECT *
                FROM route
                LIMIT 100
                """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {

                    Route route = new Route();

                    route.setRouteId(
                            rs.getInt("route_id"));

                    route.setAirlineCode(
                            rs.getString("airline_code"));

                    route.setAirlineId(
                            rs.getInt("airline_id"));

                    route.setSourceAirportCode(
                            rs.getString("source_airport_code"));

                    route.setSourceAirportId(
                            rs.getInt("source_airport_id"));

                    route.setDestinationAirportCode(
                            rs.getString("destination_airport_code"));

                    route.setDestinationAirportId(
                            rs.getInt("destination_airport_id"));

                    route.setStops(
                            rs.getInt("stops"));

                    return route;
                });
    }
    public List<Route> findBySourceAndDestination(
        String source,
        String destination) {

    String sql = """
            SELECT *
            FROM route
            WHERE source_airport_code = ?
            AND destination_airport_code = ?
            LIMIT 100
            """;

    return jdbcTemplate.query(
            sql,
            new Object[]{source, destination},
            (rs, rowNum) -> {

                Route route = new Route();

                route.setRouteId(
                        rs.getInt("route_id"));

                route.setAirlineCode(
                        rs.getString("airline_code"));

                route.setAirlineId(
                        rs.getInt("airline_id"));

                route.setSourceAirportCode(
                        rs.getString("source_airport_code"));

                route.setSourceAirportId(
                        rs.getInt("source_airport_id"));

                route.setDestinationAirportCode(
                        rs.getString("destination_airport_code"));

                route.setDestinationAirportId(
                        rs.getInt("destination_airport_id"));

                route.setStops(
                        rs.getInt("stops"));

                return route;
            });
}
}