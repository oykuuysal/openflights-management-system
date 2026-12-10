package com.openflights;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

@Repository
public class AirportRepository {

    private final DatabaseConnection database;

    public AirportRepository(DatabaseConnection database) {
        this.database = database;
    }

    // READ: List airports
    public List<Airport> findAll(
            String search,
            int limit,
            int offset) throws SQLException {

        List<Airport> airports = new ArrayList<>();

        String sql = """
            SELECT a.airport_id,
                   a.airport_name,
                   a.city,
                   c.country_name,
                   a.iata_code,
                   a.icao_code
            FROM airports a
            LEFT JOIN countries c
                ON a.country_id = c.country_id
            WHERE a.airport_name LIKE ?
               OR a.city LIKE ?
               OR c.country_name LIKE ?
               OR a.iata_code LIKE ?
            ORDER BY a.airport_id
            LIMIT ? OFFSET ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            String keyword = "%" + search + "%";

            for (int i = 1; i <= 4; i++) {
                statement.setString(i, keyword);
            }

            statement.setInt(5, limit);
            statement.setInt(6, offset);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    airports.add(new Airport(
                        result.getInt("airport_id"),
                        result.getString("airport_name"),
                        result.getString("city"),
                        result.getString("country_name"),
                        result.getString("iata_code"),
                        result.getString("icao_code")
                    ));
                }
            }
        }

        return airports;
    }


    // Count airports
    public long countAll(String search) throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM airports a
            LEFT JOIN countries c
                ON a.country_id = c.country_id
            WHERE a.airport_name LIKE ?
               OR a.city LIKE ?
               OR c.country_name LIKE ?
               OR a.iata_code LIKE ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            String keyword = "%" + search + "%";

            for (int i = 1; i <= 4; i++) {
                statement.setString(i, keyword);
            }

            try (ResultSet result = statement.executeQuery()) {

                return result.next()
                    ? result.getLong(1)
                    : 0;
            }
        }
    }


    // Country dropdown model
    public record CountryOption(
        int id,
        String name
    ) {}


    // Get countries
    public List<CountryOption> findCountries()
            throws SQLException {

        List<CountryOption> countries = new ArrayList<>();

        String sql = """
            SELECT country_id, country_name
            FROM countries
            ORDER BY country_name
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                countries.add(new CountryOption(
                    result.getInt("country_id"),
                    result.getString("country_name")
                ));
            }
        }

        return countries;
    }


    // READ: Find airport by ID
    public AirportForm findById(int id)
            throws SQLException {

        String sql = """
            SELECT *
            FROM airports
            WHERE airport_id = ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    return new AirportForm(
                        result.getInt("airport_id"),
                        result.getString("airport_name"),
                        result.getString("city"),
                        result.getObject("country_id", Integer.class),
                        result.getString("iata_code"),
                        result.getString("icao_code"),
                        result.getObject("latitude", Double.class),
                        result.getObject("longitude", Double.class),
                        result.getObject("altitude", Integer.class),
                        result.getBigDecimal("timezone_offset"),
                        result.getString("dst"),
                        result.getString("timezone_name"),
                        result.getString("airport_type"),
                        result.getString("source")
                    );
                }

                return null;
            }
        }
    }


    // CREATE
    public void insert(AirportForm airport)
            throws SQLException {

        String sql = """
            INSERT INTO airports (
                airport_name,
                city,
                country_id,
                iata_code,
                icao_code,
                latitude,
                longitude,
                altitude,
                timezone_offset,
                dst,
                timezone_name,
                airport_type,
                source,
                airport_id
            )
            VALUES (?, ?, ?, ?, ?, ?, ?,
                    ?, ?, ?, ?, ?, ?, ?)
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            bindAirport(statement, airport);

            statement.executeUpdate();
        }
    }


    // UPDATE
    public int update(AirportForm airport)
            throws SQLException {

        String sql = """
            UPDATE airports
            SET airport_name = ?,
                city = ?,
                country_id = ?,
                iata_code = ?,
                icao_code = ?,
                latitude = ?,
                longitude = ?,
                altitude = ?,
                timezone_offset = ?,
                dst = ?,
                timezone_name = ?,
                airport_type = ?,
                source = ?
            WHERE airport_id = ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            bindAirport(statement, airport);

            return statement.executeUpdate();
        }
    }


    // Bind SQL parameters
    private void bindAirport(
            PreparedStatement statement,
            AirportForm airport) throws SQLException {

        statement.setString(1, airport.airportName().trim());
        statement.setString(2, clean(airport.city()));
        statement.setObject(3, airport.countryId());
        statement.setString(4, clean(airport.iataCode()));
        statement.setString(5, clean(airport.icaoCode()));
        statement.setObject(6, airport.latitude());
        statement.setObject(7, airport.longitude());
        statement.setObject(8, airport.altitude());
        statement.setObject(9, airport.timezoneOffset());
        statement.setString(10, clean(airport.dst()));
        statement.setString(11, clean(airport.timezoneName()));
        statement.setString(12, clean(airport.airportType()));
        statement.setString(13, clean(airport.source()));
        statement.setInt(14, airport.airportId());
    }


    private String clean(String value) {

        return value == null || value.isBlank()
            ? null
            : value.trim();
    }


    // DELETE
    public int delete(int id) throws SQLException {

        String sql = """
            DELETE FROM airports
            WHERE airport_id = ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);

            return statement.executeUpdate();
        }
    }
}