package com.openflights;

import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@Repository
public class UserRepository {

    private final DatabaseConnection databaseConnection;

    public UserRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    private static final String BASE_SQL = """
        SELECT u.user_id, u.first_name, u.last_name,
               u.username, u.email, u.role,
               u.country_id, c.country_name, u.is_active
        FROM users u
        LEFT JOIN countries c
        ON u.country_id = c.country_id
        """;

    private static final String SEARCH_SQL = """
        WHERE (
            u.first_name LIKE ?
            OR u.last_name LIKE ?
            OR u.username LIKE ?
            OR u.email LIKE ?
            OR c.country_name LIKE ?
            OR CAST(u.user_id AS CHAR) = ?
        )
        """;

    private User mapUser(ResultSet rs) throws SQLException {

        return new User(
                rs.getInt("user_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("role"),
                rs.getObject("country_id", Integer.class),
                rs.getString("country_name"),
                rs.getObject("is_active", Boolean.class)
        );
    }

    private void setSearch(
            PreparedStatement ps,
            String search
    ) throws SQLException {

        String keyword = "%" + search + "%";

        for (int i = 1; i <= 5; i++) {
            ps.setString(i, keyword);
        }

        ps.setString(6, search);
    }

    public List<User> findAll(
            String search,
            int limit,
            int offset
    ) throws SQLException {

        List<User> users = new ArrayList<>();

        String sql = BASE_SQL + SEARCH_SQL
                + " ORDER BY u.user_id LIMIT ? OFFSET ?";

        try (
                Connection conn = databaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            setSearch(ps, search);

            ps.setInt(7, limit);
            ps.setInt(8, offset);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    users.add(mapUser(rs));
                }
            }
        }

        return users;
    }

    public int count(String search) throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM users u
            LEFT JOIN countries c
            ON u.country_id = c.country_id
            """ + SEARCH_SQL;

        try (
                Connection conn = databaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            setSearch(ps, search);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public User findById(int id) throws SQLException {

        String sql = BASE_SQL + " WHERE u.user_id = ?";

        try (
                Connection conn = databaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }

        return null;
    }

    public Map<Integer, String> findCountries()
            throws SQLException {

        Map<Integer, String> countries =
                new LinkedHashMap<>();

        String sql = """
            SELECT country_id, country_name
            FROM countries
            ORDER BY country_name
            """;

        try (
                Connection conn = databaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                countries.put(
                        rs.getInt("country_id"),
                        rs.getString("country_name")
                );
            }
        }

        return countries;
    }

    public int insert(
            User user,
            String passwordHash
    ) throws SQLException {

        String sql = """
            INSERT INTO users (
                first_name,
                last_name,
                username,
                email,
                password_hash,
                role,
                country_id,
                is_active
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (
                Connection conn = databaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, user.firstName());
            ps.setString(2, user.lastName());
            ps.setString(3, user.username());
            ps.setString(4, user.email());
            ps.setString(5, passwordHash);
            ps.setString(6, user.role());

            if (user.countryId() == null) {
                ps.setNull(7, Types.INTEGER);
            } else {
                ps.setInt(7, user.countryId());
            }

            ps.setBoolean(
                    8,
                    Boolean.TRUE.equals(user.isActive())
            );

            return ps.executeUpdate();
        }
    }

    public int update(
            User user,
            String passwordHash
    ) throws SQLException {

        String sql = """
            UPDATE users
            SET first_name = ?,
                last_name = ?,
                username = ?,
                email = ?,
                role = ?,
                country_id = ?,
                is_active = ?
            """;

        if (passwordHash != null) {
            sql += ", password_hash = ?";
        }

        sql += " WHERE user_id = ?";

        try (
                Connection conn = databaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, user.firstName());
            ps.setString(2, user.lastName());
            ps.setString(3, user.username());
            ps.setString(4, user.email());
            ps.setString(5, user.role());

            if (user.countryId() == null) {
                ps.setNull(6, Types.INTEGER);
            } else {
                ps.setInt(6, user.countryId());
            }

            ps.setBoolean(
                    7,
                    Boolean.TRUE.equals(user.isActive())
            );

            if (passwordHash != null) {

                ps.setString(8, passwordHash);
                ps.setInt(9, user.userId());

            } else {

                ps.setInt(8, user.userId());
            }

            return ps.executeUpdate();
        }
    }

    public int delete(int id) throws SQLException {

        String sql = """
            DELETE FROM users
            WHERE user_id = ?
            """;

        try (
                Connection conn = databaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setInt(1, id);

            return ps.executeUpdate();
        }
    }
}