package com.openflights;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

@Repository
public class AirlineRepository {

    private final DatabaseConnection database;

    public AirlineRepository(DatabaseConnection database) {
        this.database = database;
    }

    private static final String FILTER = """
        FROM airlines a
        LEFT JOIN countries c
            ON a.country_id = c.country_id
        WHERE a.airline_name LIKE ?
           OR a.iata_code LIKE ?
           OR a.icao_code LIKE ?
           OR c.country_name LIKE ?
        """;


    // READ: List airlines
    public List<Airline> findAll(
            String search,
            int limit,
            int offset) throws SQLException {

        List<Airline> airlines = new ArrayList<>();

        String sql = """
            SELECT a.*, c.country_name
            """ + FILTER + """
            ORDER BY a.airline_id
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
                    airlines.add(mapAirline(result));
                }
            }
        }

        return airlines;
    }


    // Count records
    public long countAll(String search)
            throws SQLException {

        String sql = "SELECT COUNT(*) " + FILTER;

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
                return result.next() ? result.getLong(1) : 0;
            }
        }
    }


    // READ: Find airline by ID
    public Airline findById(int id) throws SQLException {

        String sql = """
            SELECT a.*, c.country_name
            FROM airlines a
            LEFT JOIN countries c
                ON a.country_id = c.country_id
            WHERE a.airline_id = ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                    ? mapAirline(result)
                    : null;
            }
        }
    }


    // Convert SQL result into Java object
    private Airline mapAirline(ResultSet result)
            throws SQLException {

        return new Airline(
            result.getInt("airline_id"),
            result.getString("airline_name"),
            result.getString("alias"),
            result.getString("iata_code"),
            result.getString("icao_code"),
            result.getString("callsign"),
            result.getObject("country_id", Integer.class),
            result.getString("country_name"),
            result.getString("active")
        );
    }


    // CREATE
    public void insert(Airline airline)
            throws SQLException {

        String sql = """
            INSERT INTO airlines (
                airline_name,
                alias,
                iata_code,
                icao_code,
                callsign,
                country_id,
                active,
                airline_id
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            bindAirline(statement, airline);
            statement.executeUpdate();
        }
    }


    // UPDATE
    public int update(Airline airline)
            throws SQLException {

        String sql = """
            UPDATE airlines
            SET airline_name = ?,
                alias = ?,
                iata_code = ?,
                icao_code = ?,
                callsign = ?,
                country_id = ?,
                active = ?
            WHERE airline_id = ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            bindAirline(statement, airline);

            return statement.executeUpdate();
        }
    }


    // Bind parameters
    private void bindAirline(
            PreparedStatement statement,
            Airline airline) throws SQLException {

        statement.setString(1, airline.airlineName().trim());
        statement.setString(2, clean(airline.alias()));
        statement.setString(3, clean(airline.iataCode()));
        statement.setString(4, clean(airline.icaoCode()));
        statement.setString(5, clean(airline.callsign()));
        statement.setObject(6, airline.countryId());
        statement.setString(7, clean(airline.active()));
        statement.setInt(8, airline.airlineId());
    }


    private String clean(String value) {

        return value == null || value.isBlank()
            ? null
            : value.trim();
    }


    // DELETE
    public int delete(int id) throws SQLException {

        String sql = """
            DELETE FROM airlines
            WHERE airline_id = ?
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