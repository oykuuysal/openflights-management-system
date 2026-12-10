package com.openflights;

import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.Locale;

@Service
public class CustomUserDetailsService
        implements UserDetailsService {

    private final DatabaseConnection databaseConnection;

    public CustomUserDetailsService(
            DatabaseConnection databaseConnection
    ) {
        this.databaseConnection = databaseConnection;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        String sql = """
            SELECT username,
                   password_hash,
                   role,
                   is_active
            FROM users
            WHERE username = ?
            """;

        try (
                Connection conn =
                        databaseConnection.getConnection();

                PreparedStatement ps =
                        conn.prepareStatement(sql)
        ) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    throw new UsernameNotFoundException(
                            "User not found."
                    );
                }

                String role = rs.getString("role");

                return org.springframework.security
                        .core.userdetails.User
                        .withUsername(
                                rs.getString("username")
                        )
                        .password(
                                rs.getString("password_hash")
                        )
                        .roles(
                                role.toUpperCase(Locale.ROOT)
                        )
                        .disabled(
                                !rs.getBoolean("is_active")
                        )
                        .build();
            }

        } catch (SQLException e) {

            throw new org.springframework.security
                    .authentication.InternalAuthenticationServiceException(
                            "Database operation failed.",
                            e
                    );
        }
    }
}