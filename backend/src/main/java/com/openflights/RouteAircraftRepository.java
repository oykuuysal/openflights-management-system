package com.openflights;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

@Repository
public class RouteAircraftRepository {

    private final DatabaseConnection database;

    public RouteAircraftRepository(DatabaseConnection database) {
        this.database = database;
    }

    public record AircraftOption(
        int id,
        String name,
        String iataCode,
        String icaoCode
    ) {}

    // List aircraft assigned to a route

    public List<AircraftOption> findAssigned(int routeId)
            throws SQLException {

        List<AircraftOption> aircraft = new ArrayList<>();

        String sql = """
            SELECT a.aircraft_id,
                   a.aircraft_name,
                   a.iata_code,
                   a.icao_code
            FROM route_aircraft ra
            JOIN aircraft a
                ON ra.aircraft_id = a.aircraft_id
            WHERE ra.route_id = ?
            ORDER BY a.aircraft_name
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setInt(1, routeId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    aircraft.add(new AircraftOption(
                        result.getInt("aircraft_id"),
                        result.getString("aircraft_name"),
                        result.getString("iata_code"),
                        result.getString("icao_code")
                    ));
                }
            }
        }

        return aircraft;
    }

    // List available aircraft

    public List<AircraftOption> findAvailable(int routeId)
            throws SQLException {

        List<AircraftOption> aircraft = new ArrayList<>();

        String sql = """
            SELECT aircraft_id,
                   aircraft_name,
                   iata_code,
                   icao_code
            FROM aircraft a
            WHERE NOT EXISTS (
                SELECT 1
                FROM route_aircraft ra
                WHERE ra.aircraft_id = a.aircraft_id
                  AND ra.route_id = ?
            )
            ORDER BY aircraft_name
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setInt(1, routeId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    aircraft.add(new AircraftOption(
                        result.getInt("aircraft_id"),
                        result.getString("aircraft_name"),
                        result.getString("iata_code"),
                        result.getString("icao_code")
                    ));
                }
            }
        }

        return aircraft;
    }

    // Assign aircraft to a route

    public int assign(int routeId, int aircraftId)
            throws SQLException {

        String sql = """
            INSERT INTO route_aircraft
                (route_id, aircraft_id)
            VALUES (?, ?)
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setInt(1, routeId);
            statement.setInt(2, aircraftId);

            return statement.executeUpdate();
        }
    }

    // Remove aircraft association

    public int remove(int routeId, int aircraftId)
            throws SQLException {

        String sql = """
            DELETE FROM route_aircraft
            WHERE route_id = ?
              AND aircraft_id = ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setInt(1, routeId);
            statement.setInt(2, aircraftId);

            return statement.executeUpdate();
        }
    }
}