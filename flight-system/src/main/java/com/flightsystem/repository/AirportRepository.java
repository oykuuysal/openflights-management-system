package com.flightsystem.repository;

import com.flightsystem.model.Airport;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AirportRepository {

    private final JdbcTemplate jdbcTemplate;

    public AirportRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Airport> findAll() {

        String sql =
                "SELECT * FROM airport";

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {

                    Airport airport = new Airport();

                    airport.setAirportId(
                            rs.getInt("airport_id"));

                    airport.setName(
                            rs.getString("name"));

                    airport.setCity(
                            rs.getString("city"));

                    airport.setCountry(
                            rs.getString("country"));

                    airport.setIata(
                            rs.getString("iata"));

                    airport.setLatitude(
                            rs.getDouble("latitude"));

                    airport.setLongitude(
                            rs.getDouble("longitude"));

                    return airport;
                });
    }
    public List<Airport> findByCountry(
        String country) {

    String sql = """
            SELECT *
            FROM airport
            WHERE country = ?
            LIMIT 100
            """;

        return jdbcTemplate.query(
            sql,
            new Object[]{country},
            (rs, rowNum) -> {

                Airport airport = new Airport();

                airport.setAirportId(
                        rs.getInt("airport_id"));

                airport.setName(
                        rs.getString("name"));

                airport.setCity(
                        rs.getString("city"));

                airport.setCountry(
                        rs.getString("country"));

                airport.setIata(
                        rs.getString("iata"));

                airport.setLatitude(
                        rs.getDouble("latitude"));

                airport.setLongitude(
                        rs.getDouble("longitude"));

                return airport;
            });
        }
        public List<String> findDestinationsByAirport(
        String airportCode) {

    String sql = """
            SELECT DISTINCT
                   destination_airport_code
            FROM route
            WHERE source_airport_code = ?
            ORDER BY destination_airport_code
            """;

    return jdbcTemplate.queryForList(
            sql,
            String.class,
            airportCode);
        }
}
