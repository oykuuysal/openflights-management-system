package com.openflights;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final DatabaseConnection database;

    public DashboardController(DatabaseConnection database) {
        this.database = database;
    }

    @GetMapping("/")
    public String dashboard(Model model) throws SQLException {

        try (Connection connection = database.getConnection()) {

            model.addAttribute("airportCount",
                countRecords(connection, "airports"));

            model.addAttribute("airlineCount",
                countRecords(connection, "airlines"));

            model.addAttribute("routeCount",
                countRecords(connection, "routes"));

            model.addAttribute("aircraftCount",
                countRecords(connection, "aircraft"));

            model.addAttribute("countryCount",
                countRecords(connection, "countries"));

            model.addAttribute("userCount",
                countRecords(connection, "users"));
        }

        return "index";
    }

    private long countRecords(
            Connection connection,
            String table) throws SQLException {

        String sql = switch (table) {
            case "airports" -> "SELECT COUNT(*) FROM airports";
            case "airlines" -> "SELECT COUNT(*) FROM airlines";
            case "routes" -> "SELECT COUNT(*) FROM routes";
            case "aircraft" -> "SELECT COUNT(*) FROM aircraft";
            case "countries" -> "SELECT COUNT(*) FROM countries";
            case "users" -> "SELECT COUNT(*) FROM users";
            default -> throw new IllegalArgumentException("Invalid table");
        };

        try (
            PreparedStatement statement =
                connection.prepareStatement(sql);

            ResultSet result = statement.executeQuery()
        ) {
            return result.next() ? result.getLong(1) : 0;
        }
    }
}