package com.openflights;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DatabaseTestController {

    private final DatabaseConnection database;

    public DatabaseTestController(
            DatabaseConnection database) {
        this.database = database;
    }

    @GetMapping("/test-db")
    public String testDatabase() {

        String sql = "SELECT COUNT(*) FROM airports";

        try (
            Connection connection = database.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            if (result.next()) {

                return "Database connection successful! "
                    + "Total airports: "
                    + result.getInt(1);
            }

            return "No result found.";

        } catch (SQLException e) {

            System.err.println(e.getMessage());
            return "Database connection failed.";
        }
    }
}