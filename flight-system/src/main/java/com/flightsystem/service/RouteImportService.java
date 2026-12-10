package com.flightsystem.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileReader;

@Service
public class RouteImportService {

    private final JdbcTemplate jdbcTemplate;

    public RouteImportService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void importRoutes() throws Exception {

        BufferedReader reader =
                new BufferedReader(
                        new FileReader("data/routes.dat"));

        String line;

        while ((line = reader.readLine()) != null) {

            String[] parts = line.split(",");

            if (parts.length < 8) {
                continue;
            }

            try {

                String airlineCode = parts[0];

                Integer airlineId =
                        parts[1].equals("\\N")
                                ? null
                                : Integer.parseInt(parts[1]);

                String sourceAirportCode =
                        parts[2];

                Integer sourceAirportId =
                        parts[3].equals("\\N")
                                ? null
                                : Integer.parseInt(parts[3]);

                String destinationAirportCode =
                        parts[4];

                Integer destinationAirportId =
                        parts[5].equals("\\N")
                                ? null
                                : Integer.parseInt(parts[5]);

                Integer stops =
                        Integer.parseInt(parts[7]);

                jdbcTemplate.update(
                        """
                        INSERT INTO route
                        (
                            airline_code,
                            airline_id,
                            source_airport_code,
                            source_airport_id,
                            destination_airport_code,
                            destination_airport_id,
                            stops
                        )
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        """,
                        airlineCode,
                        airlineId,
                        sourceAirportCode,
                        sourceAirportId,
                        destinationAirportCode,
                        destinationAirportId,
                        stops
                );

            } catch (Exception ignored) {

            }
        }

        reader.close();
    }
}