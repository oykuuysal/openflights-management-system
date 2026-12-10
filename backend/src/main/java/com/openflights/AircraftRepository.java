package com.openflights;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

@Repository
public class AircraftRepository {

    private final DatabaseConnection database;

    public AircraftRepository(DatabaseConnection database) {
        this.database = database;
    }

    private static final String FILTER = """
        FROM aircraft
        WHERE aircraft_name LIKE ?
           OR iata_code LIKE ?
           OR icao_code LIKE ?
           OR manufacturer LIKE ?
           OR aircraft_category LIKE ?
        """;

    // READ
    public List<Aircraft> findAll(
            String search,
            int limit,
            int offset) throws SQLException {

        List<Aircraft> aircraft = new ArrayList<>();

        String sql = "SELECT * " + FILTER + """
            ORDER BY aircraft_id
            LIMIT ? OFFSET ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            String keyword = "%" + search + "%";

            for (int i = 1; i <= 5; i++) {
                statement.setString(i, keyword);
            }

            statement.setInt(6, limit);
            statement.setInt(7, offset);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    aircraft.add(mapAircraft(result));
                }
            }
        }

        return aircraft;
    }

    // COUNT
    public long countAll(String search) throws SQLException {

        String sql = "SELECT COUNT(*) " + FILTER;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            String keyword = "%" + search + "%";

            for (int i = 1; i <= 5; i++) {
                statement.setString(i, keyword);
            }

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getLong(1) : 0;
            }
        }
    }

    // FIND BY ID
    public Aircraft findById(int id) throws SQLException {

        String sql = """
            SELECT *
            FROM aircraft
            WHERE aircraft_id = ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {

                return result.next()
                    ? mapAircraft(result)
                    : null;
            }
        }
    }

    private Aircraft mapAircraft(ResultSet result)
            throws SQLException {

        return new Aircraft(
            result.getInt("aircraft_id"),
            result.getString("aircraft_name"),
            result.getString("iata_code"),
            result.getString("icao_code"),
            result.getString("manufacturer"),
            result.getObject("passenger_capacity", Integer.class),
            result.getString("aircraft_category"),
            result.getString("description")
        );
    }

    // CREATE
    public void insert(Aircraft aircraft)
            throws SQLException {

        String sql = """
            INSERT INTO aircraft (
                aircraft_name,
                iata_code,
                icao_code,
                manufacturer,
                passenger_capacity,
                aircraft_category,
                description
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            bindAircraft(statement, aircraft);

            statement.executeUpdate();
        }
    }

    // UPDATE
    public int update(int id, Aircraft aircraft)
            throws SQLException {

        String sql = """
            UPDATE aircraft
            SET aircraft_name = ?,
                iata_code = ?,
                icao_code = ?,
                manufacturer = ?,
                passenger_capacity = ?,
                aircraft_category = ?,
                description = ?
            WHERE aircraft_id = ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            bindAircraft(statement, aircraft);

            statement.setInt(8, id);

            return statement.executeUpdate();
        }
    }

    private void bindAircraft(
            PreparedStatement statement,
            Aircraft aircraft) throws SQLException {

        statement.setString(1, aircraft.aircraftName().trim());
        statement.setString(2, clean(aircraft.iataCode()));
        statement.setString(3, clean(aircraft.icaoCode()));
        statement.setString(4, clean(aircraft.manufacturer()));
        statement.setObject(5, aircraft.passengerCapacity());
        statement.setString(6, clean(aircraft.aircraftCategory()));
        statement.setString(7, clean(aircraft.description()));
    }

    private String clean(String value) {

        return value == null || value.isBlank()
            ? null
            : value.trim();
    }

    // DELETE
    public int delete(int id) throws SQLException {

        String sql = """
            DELETE FROM aircraft
            WHERE aircraft_id = ?
            AND NOT EXISTS (
                SELECT 1
                FROM route_aircraft
                WHERE route_aircraft.aircraft_id =
                      aircraft.aircraft_id
            )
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