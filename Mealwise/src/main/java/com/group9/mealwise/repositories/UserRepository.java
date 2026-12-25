
package com.group9.mealwise.repositories;

import com.group9.mealwise.models.User;
import com.group9.mealwise.utils.DatabaseConfig;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Talks to the users table with JDBC.
 * PreparedStatement is used so values are not joined into the SQL string.
 */
public class UserRepository {

    // Register a new user
    public User registerUser(User user) throws SQLException {

        String sql = """
                INSERT INTO users (full_name, email, password_hash, city)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, user.getFullName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getCity());

            int rowsInserted = statement.executeUpdate();

            if (rowsInserted == 0) {
                throw new SQLException("User registration failed.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setUserId(keys.getInt(1));
                } else {
                    throw new SQLException(
                            "User registration succeeded but no ID was returned."
                    );
                }
            }

            return user;
        }
    }

    // Find a user by email
    public Optional<User> findUserByEmail(String email)
            throws SQLException {

        String sql = """
                SELECT user_id, full_name, email,
                       password_hash, city, created_at
                FROM users
                WHERE email = ?
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    User user = mapUser(result);
                    return Optional.of(user);
                }
            }
        }

        return Optional.empty();
    }

    // Check whether an email already exists
    public boolean emailExists(String email) throws SQLException {

        String sql = "SELECT 1 FROM users WHERE email = ? LIMIT 1";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    // Map database records to the User model
    private User mapUser(ResultSet result) throws SQLException {

        User user = new User();

        user.setUserId(result.getInt("user_id"));
        user.setFullName(result.getString("full_name"));
        user.setEmail(result.getString("email"));
        user.setPasswordHash(result.getString("password_hash"));
        user.setCity(result.getString("city"));

        Timestamp createdAt = result.getTimestamp("created_at");

        if (createdAt != null) {
            user.setCreatedAt(createdAt.toLocalDateTime());
        }

        return user;
    }
}
