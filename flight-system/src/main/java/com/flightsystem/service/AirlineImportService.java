package com.flightsystem.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileReader;

@Service
public class AirlineImportService {

    private final JdbcTemplate jdbcTemplate;

    public AirlineImportService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void importAirlines() throws Exception {

        BufferedReader reader =
                new BufferedReader(
                        new FileReader("data/airlines.dat"));

        String line;

        while ((line = reader.readLine()) != null) {

            String[] parts =
                    line.split(",(?=([^\"]*\"[^\"]*\")*[^\"]*$)");

            if (parts.length < 8) {
                continue;
            }

            try {

                Integer airlineId =
                        Integer.parseInt(
                                parts[0].replace("\"", ""));

                String name =
                        parts[1].replace("\"", "");

                String alias =
                        parts[2].replace("\"", "");

                String iata =
                        parts[3].replace("\"", "");

                String icao =
                        parts[4].replace("\"", "");

                String callsign =
                        parts[5].replace("\"", "");

                String country =
                        parts[6].replace("\"", "");

                String active =
                        parts[7].replace("\"", "");

                jdbcTemplate.update(
                        """
                        INSERT INTO airline
                        (
                            airline_id,
                            name,
                            alias,
                            iata,
                            icao,
                            callsign,
                            country,
                            active
                        )
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                        ON CONFLICT (airline_id)
                        DO NOTHING
                        """,
                        airlineId,
                        name,
                        alias,
                        iata,
                        icao,
                        callsign,
                        country,
                        active
                );

            } catch (Exception ignored) {

            }
        }

        reader.close();
    }
}