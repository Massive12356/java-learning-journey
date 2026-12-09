package com.group9.project1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Contains all JDBC SQL operations. Controllers call this class and should not
 * contain SQL themselves. This separation makes the database code easier to test.
 */
public class UserRepository {

    private final String databaseUrl;

    public UserRepository() {
        String host = DatabaseConfig.host();
        int port = DatabaseConfig.port();
        String databaseName = DatabaseConfig.databaseName();

        this.databaseUrl = "jdbc:mysql://" + host + ":" + port + "/" + databaseName
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

        // Ensure the configured database exists during the first repository use.
        initializeDatabase();
    }

    private void initializeDatabase() {
        String serverUrl = "jdbc:mysql://" + DatabaseConfig.host() + ":" + DatabaseConfig.port()
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

        try (Connection connection = DriverManager.getConnection(
                serverUrl, DatabaseConfig.username(), DatabaseConfig.password());
             Statement statement = connection.createStatement()) {

            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + safeIdentifier(DatabaseConfig.databaseName())
                    + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        } catch (SQLException exception) {
            throw new IllegalStateException("Cannot connect to MySQL. Check that MySQL is running and DB settings are correct.", exception);
        }

    }

    private String safeIdentifier(String name) {
        // Database names are read from configuration, not user input.
        // Replacing backticks prevents the CREATE DATABASE statement being broken by a quote.
        return name.replace("`", "");
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(databaseUrl, DatabaseConfig.username(), DatabaseConfig.password());
    }

    public boolean usernameExists(String username) {
        String sql = "SELECT 1 FROM users WHERE username = ?";

        // PreparedStatement placeholders (the ? marks) prevent SQL injection.
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not check the username.", exception);
        }
    }

    public void registerUser(String firstName, String lastName, String username, String passwordHash) {
        String sql = "INSERT INTO users (first_name, last_name, username, `password`) VALUES (?, ?, ?, ?)";

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, firstName);
            statement.setString(2, lastName);
            statement.setString(3, username);
            statement.setString(4, passwordHash);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not register the user. The username may already exist.", exception);
        }
    }

    public User findByUsername(String username) {
        String sql = "SELECT id, first_name, last_name, username, `password` FROM users WHERE username = ?";

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }

                return new User(
                        result.getLong("id"),
                        result.getString("first_name"),
                        result.getString("last_name"),
                        result.getString("username"),
                        result.getString("password")
                );
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not read the user from MySQL.", exception);
        }
    }
}

