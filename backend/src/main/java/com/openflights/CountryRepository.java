package com.openflights;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

@Repository
public class CountryRepository {

    private final DatabaseConnection database;

    public CountryRepository(DatabaseConnection database) {
        this.database = database;
    }

    private static final String FILTER = """
        FROM countries
        WHERE country_name LIKE ?
           OR iso_code LIKE ?
           OR dafif_code LIKE ?
        """;

    // READ
    public List<Country> findAll(
            String search,
            int limit,
            int offset) throws SQLException {

        List<Country> countries = new ArrayList<>();

        String sql = "SELECT * " + FILTER + """
            ORDER BY country_id
            LIMIT ? OFFSET ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            String keyword = "%" + search + "%";

            for (int i = 1; i <= 3; i++) {
                statement.setString(i, keyword);
            }

            statement.setInt(4, limit);
            statement.setInt(5, offset);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    countries.add(mapCountry(result));
                }
            }
        }

        return countries;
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

            for (int i = 1; i <= 3; i++) {
                statement.setString(i, keyword);
            }

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getLong(1) : 0;
            }
        }
    }

    // FIND BY ID
    public Country findById(int id) throws SQLException {

        String sql = """
            SELECT *
            FROM countries
            WHERE country_id = ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {

                return result.next()
                    ? mapCountry(result)
                    : null;
            }
        }
    }

    private Country mapCountry(ResultSet result)
            throws SQLException {

        return new Country(
            result.getInt("country_id"),
            result.getString("country_name"),
            result.getString("iso_code"),
            result.getString("dafif_code"),
            result.getString("description")
        );
    }

    // CREATE
    public void insert(Country country)
            throws SQLException {

        String sql = """
            INSERT INTO countries (
                country_name,
                iso_code,
                dafif_code,
                description
            )
            VALUES (?, ?, ?, ?)
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            bindCountry(statement, country);

            statement.executeUpdate();
        }
    }

    // UPDATE
    public int update(int id, Country country)
            throws SQLException {

        String sql = """
            UPDATE countries
            SET country_name = ?,
                iso_code = ?,
                dafif_code = ?,
                description = ?
            WHERE country_id = ?
            """;

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            bindCountry(statement, country);
            statement.setInt(5, id);

            return statement.executeUpdate();
        }
    }

    private void bindCountry(
            PreparedStatement statement,
            Country country) throws SQLException {

        statement.setString(
            1, country.countryName().trim());

        statement.setString(
            2, clean(country.isoCode()));

        statement.setString(
            3, clean(country.dafifCode()));

        statement.setString(
            4, clean(country.description()));
    }

    private String clean(String value) {

        return value == null || value.isBlank()
            ? null
            : value.trim();
    }

    // DELETE
    public int delete(int id) throws SQLException {

        String sql = """
            DELETE FROM countries
            WHERE country_id = ?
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