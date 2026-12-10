package com.openflights;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

@Repository
public class RouteRepository {

    private final DatabaseConnection database;

    public RouteRepository(DatabaseConnection database) {
        this.database = database;
    }

    private static final String FILTER = """
        FROM routes r
        LEFT JOIN airlines a
            ON r.airline_id = a.airline_id
        LEFT JOIN airports s
            ON r.source_airport_id = s.airport_id
        LEFT JOIN airports d
            ON r.destination_airport_id = d.airport_id
        WHERE (
               ? = ''
            OR a.airline_name LIKE ?
            OR s.airport_name LIKE ?
            OR d.airport_name LIKE ?
            OR s.city LIKE ?
            OR d.city LIKE ?
            OR r.airline_code LIKE ?
            OR r.source_airport_code LIKE ?
            OR r.destination_airport_code LIKE ?
        )
        """;

    // READ
    public List<Route> findAll(
            String search,
            int limit,
            int offset) throws SQLException {

        List<Route> routes = new ArrayList<>();

        String sql = """
            SELECT r.*,
                   a.airline_name,
                   s.airport_name AS source_airport_name,
                   d.airport_name AS destination_airport_name
            """ + FILTER + """
            ORDER BY r.route_id
            LIMIT ? OFFSET ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            bindSearch(statement, search);

            statement.setInt(10, limit);
            statement.setInt(11, offset);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    routes.add(mapRoute(result));
                }
            }
        }

        return routes;
    }

    // COUNT
    public long countAll(String search) throws SQLException {

        String sql = "SELECT COUNT(*) " + FILTER;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            bindSearch(statement, search);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getLong(1) : 0;
            }
        }
    }

    private void bindSearch(
            PreparedStatement statement,
            String search) throws SQLException {

        String value = search == null ? "" : search.trim();
        String keyword = "%" + value + "%";

        statement.setString(1, value);

        for (int i = 2; i <= 9; i++) {
            statement.setString(i, keyword);
        }
    }

    // FIND BY ID
    public Route findById(int id) throws SQLException {

        String sql = """
            SELECT r.*,
                   a.airline_name,
                   s.airport_name AS source_airport_name,
                   d.airport_name AS destination_airport_name
            FROM routes r
            LEFT JOIN airlines a
                ON r.airline_id = a.airline_id
            LEFT JOIN airports s
                ON r.source_airport_id = s.airport_id
            LEFT JOIN airports d
                ON r.destination_airport_id = d.airport_id
            WHERE r.route_id = ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapRoute(result) : null;
            }
        }
    }

    private Route mapRoute(ResultSet result)
            throws SQLException {

        return new Route(
            result.getInt("route_id"),
            result.getObject("airline_id", Integer.class),
            result.getString("airline_name"),
            result.getObject("source_airport_id", Integer.class),
            result.getString("source_airport_name"),
            result.getObject("destination_airport_id", Integer.class),
            result.getString("destination_airport_name"),
            result.getString("airline_code"),
            result.getString("source_airport_code"),
            result.getString("destination_airport_code"),
            result.getString("codeshare"),
            result.getObject("stops", Integer.class),
            result.getString("equipment")
        );
    }

    // Dropdown options
    public record Option(int id, String name, String code) {}

    public List<Option> findAirlines() throws SQLException {

        String sql = """
            SELECT airline_id AS id,
                   airline_name AS name,
                   iata_code AS code
            FROM airlines
            WHERE airline_id > 0
            ORDER BY airline_name
            """;

        return findOptions(sql);
    }

    public List<Option> findAirports() throws SQLException {

        String sql = """
            SELECT airport_id AS id,
                   airport_name AS name,
                   iata_code AS code
            FROM airports
            ORDER BY airport_name
            """;

        return findOptions(sql);
    }

    private List<Option> findOptions(String sql)
            throws SQLException {

        List<Option> options = new ArrayList<>();

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {
            while (result.next()) {
                options.add(new Option(
                    result.getInt("id"),
                    result.getString("name"),
                    result.getString("code")
                ));
            }
        }

        return options;
    }

    // CREATE
    public int insert(
            int airlineId,
            int sourceAirportId,
            int destinationAirportId,
            String codeshare,
            int stops) throws SQLException {

        String sql = """
            INSERT INTO routes (
                airline_id,
                source_airport_id,
                destination_airport_id,
                airline_code,
                source_airport_code,
                destination_airport_code,
                codeshare,
                stops
            )
            SELECT a.airline_id,
                   s.airport_id,
                   d.airport_id,
                   COALESCE(NULLIF(a.iata_code, ''), a.icao_code),
                   COALESCE(NULLIF(s.iata_code, ''), s.icao_code),
                   COALESCE(NULLIF(d.iata_code, ''), d.icao_code),
                   ?,
                   ?
            FROM airlines a
            CROSS JOIN airports s
            CROSS JOIN airports d
            WHERE a.airline_id = ?
              AND s.airport_id = ?
              AND d.airport_id = ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            statement.setString(1, codeshare);
            statement.setInt(2, stops);
            statement.setInt(3, airlineId);
            statement.setInt(4, sourceAirportId);
            statement.setInt(5, destinationAirportId);

            if (statement.executeUpdate() != 1) {
                throw new SQLException("Invalid airline or airport.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

            throw new SQLException("Route ID not returned.");
        }
    }

    // UPDATE
    public int update(
            int routeId,
            int airlineId,
            int sourceAirportId,
            int destinationAirportId,
            String codeshare,
            int stops) throws SQLException {

        String sql = """
            UPDATE routes r
            JOIN airlines a ON a.airline_id = ?
            JOIN airports s ON s.airport_id = ?
            JOIN airports d ON d.airport_id = ?
            SET r.airline_code =
                    CASE WHEN r.airline_id = a.airline_id
                    THEN r.airline_code
                    ELSE COALESCE(NULLIF(a.iata_code, ''), a.icao_code)
                    END,
                r.source_airport_code =
                    CASE WHEN r.source_airport_id = s.airport_id
                    THEN r.source_airport_code
                    ELSE COALESCE(NULLIF(s.iata_code, ''), s.icao_code)
                    END,
                r.destination_airport_code =
                    CASE WHEN r.destination_airport_id = d.airport_id
                    THEN r.destination_airport_code
                    ELSE COALESCE(NULLIF(d.iata_code, ''), d.icao_code)
                    END,
                r.airline_id = a.airline_id,
                r.source_airport_id = s.airport_id,
                r.destination_airport_id = d.airport_id,
                r.codeshare = ?,
                r.stops = ?
            WHERE r.route_id = ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            statement.setInt(1, airlineId);
            statement.setInt(2, sourceAirportId);
            statement.setInt(3, destinationAirportId);
            statement.setString(4, codeshare);
            statement.setInt(5, stops);
            statement.setInt(6, routeId);

            return statement.executeUpdate();
        }
    }

    // DELETE
    public int delete(int routeId) throws SQLException {

        String sql = """
            DELETE FROM routes
            WHERE route_id = ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            statement.setInt(1, routeId);

            return statement.executeUpdate();
        }
    }
}