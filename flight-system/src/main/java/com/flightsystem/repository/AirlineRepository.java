package com.flightsystem.repository;

import com.flightsystem.model.Airline;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AirlineRepository {

    private final JdbcTemplate jdbcTemplate;

    public AirlineRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Airline> findAll() {

        String sql = "SELECT * FROM airline";

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {

                    Airline airline = new Airline();

                    airline.setAirlineId(
                            rs.getInt("airline_id"));

                    airline.setName(
                            rs.getString("name"));

                    airline.setCountry(
                            rs.getString("country"));

                    airline.setIata(
                            rs.getString("iata"));

                    return airline;
                });
    }
    public List<Airline> findByCountry(
        String country) {

    String sql = """
            SELECT *
            FROM airline
            WHERE country = ?
            LIMIT 100
            """;

         return jdbcTemplate.query(
            sql,
            new Object[]{country},
            (rs, rowNum) -> {

                Airline airline = new Airline();

                airline.setAirlineId(
                        rs.getInt("airline_id"));

                airline.setName(
                        rs.getString("name"));

                airline.setCountry(
                        rs.getString("country"));

                airline.setIata(
                        rs.getString("iata"));

                return airline;
            });
        }
}