package com.openflights;

import org.springframework.stereotype.Repository;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class FavoriteRouteRepository {

    private final DatabaseConnection databaseConnection;

    public FavoriteRouteRepository(
            DatabaseConnection databaseConnection
    ) {
        this.databaseConnection = databaseConnection;
    }

    private static final String BASE_QUERY = """
        SELECT f.favorite_id,
               f.user_id,
               u.username,
               f.route_id,
               a.airline_name,
               r.source_airport_code,
               r.destination_airport_code,
               f.favorite_name,
               f.notes,
               f.priority,
               f.travel_purpose,
               f.planned_travel_date
        FROM favorite_routes f
        JOIN users u ON f.user_id = u.user_id
        JOIN routes r ON f.route_id = r.route_id
        LEFT JOIN airlines a ON r.airline_id = a.airline_id
        """;

    private static final String SEARCH_QUERY = """
        (
               u.username LIKE ?
            OR f.favorite_name LIKE ?
            OR a.airline_name LIKE ?
            OR r.source_airport_code LIKE ?
            OR r.destination_airport_code LIKE ?
            OR f.travel_purpose LIKE ?
            OR CAST(f.route_id AS CHAR) LIKE ?
        )
        """;

    private FavoriteRoute mapRow(ResultSet rs)
            throws SQLException {

        Date date = rs.getDate("planned_travel_date");

        return new FavoriteRoute(
            rs.getInt("favorite_id"),
            rs.getInt("user_id"),
            rs.getString("username"),
            rs.getInt("route_id"),
            rs.getString("airline_name"),
            rs.getString("source_airport_code"),
            rs.getString("destination_airport_code"),
            rs.getString("favorite_name"),
            rs.getString("notes"),
            rs.getObject("priority", Integer.class),
            rs.getString("travel_purpose"),
            date == null ? null : date.toLocalDate()
        );
    }

    public List<FavoriteRoute> findAll(String search)
            throws SQLException {

        List<FavoriteRoute> favorites = new ArrayList<>();

        String sql = BASE_QUERY
                + " WHERE " + SEARCH_QUERY
                + " ORDER BY f.favorite_id DESC";

        String keyword = "%" + search + "%";

        try (
            Connection connection =
                    databaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            for (int i = 1; i <= 7; i++) {
                statement.setString(i, keyword);
            }

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    favorites.add(mapRow(rs));
                }
            }
        }

        return favorites;
    }

    public List<FavoriteRoute> findByUserId(
            int userId,
            String search
    ) throws SQLException {

        List<FavoriteRoute> favorites = new ArrayList<>();

        String sql = BASE_QUERY
                + " WHERE f.user_id = ? AND "
                + SEARCH_QUERY
                + " ORDER BY f.favorite_id DESC";

        String keyword = "%" + search + "%";

        try (
            Connection connection =
                    databaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(1, userId);

            for (int i = 2; i <= 8; i++) {
                statement.setString(i, keyword);
            }

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    favorites.add(mapRow(rs));
                }
            }
        }

        return favorites;
    }

    public FavoriteRoute findById(int id)
            throws SQLException {

        String sql = BASE_QUERY
                + " WHERE f.favorite_id = ?";

        try (
            Connection connection =
                    databaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }

    public FavoriteRoute findByIdAndUserId(
            int favoriteId,
            int userId
    ) throws SQLException {

        String sql = BASE_QUERY + """
            WHERE f.favorite_id = ?
              AND f.user_id = ?
            """;

        try (
            Connection connection =
                    databaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(1, favoriteId);
            statement.setInt(2, userId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }

    public Integer findUserIdByUsername(String username)
            throws SQLException {

        String sql = """
            SELECT user_id
            FROM users
            WHERE username = ?
              AND is_active = 1
            """;

        try (
            Connection connection =
                    databaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setString(1, username);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("user_id");
                }
            }
        }

        return null;
    }

    public record UserOption(
        int userId,
        String username
    ) {}

    public List<UserOption> findUsers()
            throws SQLException {

        List<UserOption> users = new ArrayList<>();

        String sql = """
            SELECT user_id, username
            FROM users
            ORDER BY username
            """;

        try (
            Connection connection =
                    databaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql);

            ResultSet rs = statement.executeQuery()
        ) {

            while (rs.next()) {

                users.add(new UserOption(
                    rs.getInt("user_id"),
                    rs.getString("username")
                ));
            }
        }

        return users;
    }

    public int insert(
        int userId,
        int routeId,
        String favoriteName,
        String notes,
        int priority,
        String travelPurpose,
        LocalDate plannedTravelDate
    ) throws SQLException {

        String sql = """
            INSERT INTO favorite_routes
            (user_id, route_id, favorite_name, notes,
             priority, travel_purpose, planned_travel_date)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (
            Connection connection =
                    databaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(1, userId);
            statement.setInt(2, routeId);
            statement.setString(3, favoriteName);
            statement.setString(4, notes);
            statement.setInt(5, priority);
            statement.setString(6, travelPurpose);

            if (plannedTravelDate == null) {

                statement.setNull(7, Types.DATE);

            } else {

                statement.setDate(
                    7, Date.valueOf(plannedTravelDate)
                );
            }

            return statement.executeUpdate();
        }
    }

    public int update(
        int favoriteId,
        int userId,
        int routeId,
        String favoriteName,
        String notes,
        int priority,
        String travelPurpose,
        LocalDate plannedTravelDate
    ) throws SQLException {

        String sql = """
            UPDATE favorite_routes
            SET user_id = ?,
                route_id = ?,
                favorite_name = ?,
                notes = ?,
                priority = ?,
                travel_purpose = ?,
                planned_travel_date = ?
            WHERE favorite_id = ?
            """;

        try (
            Connection connection =
                    databaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(1, userId);
            statement.setInt(2, routeId);
            statement.setString(3, favoriteName);
            statement.setString(4, notes);
            statement.setInt(5, priority);
            statement.setString(6, travelPurpose);

            if (plannedTravelDate == null) {

                statement.setNull(7, Types.DATE);

            } else {

                statement.setDate(
                    7, Date.valueOf(plannedTravelDate)
                );
            }

            statement.setInt(8, favoriteId);

            return statement.executeUpdate();
        }
    }

    public int updateOwned(
        int favoriteId,
        int userId,
        int routeId,
        String favoriteName,
        String notes,
        int priority,
        String travelPurpose,
        LocalDate plannedTravelDate
    ) throws SQLException {

        String sql = """
            UPDATE favorite_routes
            SET route_id = ?,
                favorite_name = ?,
                notes = ?,
                priority = ?,
                travel_purpose = ?,
                planned_travel_date = ?
            WHERE favorite_id = ?
              AND user_id = ?
            """;

        try (
            Connection connection =
                    databaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(1, routeId);
            statement.setString(2, favoriteName);
            statement.setString(3, notes);
            statement.setInt(4, priority);
            statement.setString(5, travelPurpose);

            if (plannedTravelDate == null) {

                statement.setNull(6, Types.DATE);

            } else {

                statement.setDate(
                    6, Date.valueOf(plannedTravelDate)
                );
            }

            statement.setInt(7, favoriteId);
            statement.setInt(8, userId);

            return statement.executeUpdate();
        }
    }

    public int delete(int id)
            throws SQLException {

        String sql = """
            DELETE FROM favorite_routes
            WHERE favorite_id = ?
            """;

        try (
            Connection connection =
                    databaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);

            return statement.executeUpdate();
        }
    }

    public int deleteOwned(
            int favoriteId,
            int userId
    ) throws SQLException {

        String sql = """
            DELETE FROM favorite_routes
            WHERE favorite_id = ?
              AND user_id = ?
            """;

        try (
            Connection connection =
                    databaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(1, favoriteId);
            statement.setInt(2, userId);

            return statement.executeUpdate();
        }
    }
}