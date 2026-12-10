package com.flightsystem.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileReader;

@Service
public class AirportImportService {

    private final JdbcTemplate jdbcTemplate;

    public AirportImportService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void importAirports() throws Exception {

        BufferedReader reader =
                new BufferedReader(
                        new FileReader("data/airports.dat"));

        String line;

        while ((line = reader.readLine()) != null) {

            String[] parts =
                    line.split(",(?=([^\"]*\"[^\"]*\")*[^\"]*$)");

            if (parts.length < 8) {
                continue;
            }

            try {

                Integer airportId =
                        Integer.parseInt(parts[0].replace("\"", ""));

                String name =
                        parts[1].replace("\"", "");

                String city =
                        parts[2].replace("\"", "");

                String country =
                        parts[3].replace("\"", "");

                String iata =
                        parts[4].replace("\"", "");

                Double latitude =
                        Double.parseDouble(parts[6]);

                Double longitude =
                        Double.parseDouble(parts[7]);

                jdbcTemplate.update(
                        """
                        INSERT INTO airport
                        (airport_id,name,city,country,iata,latitude,longitude)
                        VALUES (?,?,?,?,?,?,?)
                        ON CONFLICT (airport_id) DO NOTHING
                        """,
                        airportId,
                        name,
                        city,
                        country,
                        iata,
                        latitude,
                        longitude
                );

            } catch (Exception ignored) {
            }
        }

        reader.close();
    }
}
