
package com.group9.mealwise.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Opens a JDBC connection to the local MySQL database mealwise_db.
 * Change USERNAME and PASSWORD to match the MySQL account on your computer.
 */
public class DatabaseConfig {

    private static final String URL =
            "jdbc:mysql://localhost:3306/mealwise_db";

    private static final String USERNAME = "root";

    // Replace with your actual MySQL root password
    private static final String PASSWORD = "massive123";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                URL,
                USERNAME,
                PASSWORD
        );
    }

    public static void testConnection() {

        try (Connection connection = getConnection()) {

            if (connection != null && connection.isValid(2)) {
                System.out.println("=================================");
                System.out.println("Mealwise Database Connected!");
                System.out.println("Database: mealwise_db");
                System.out.println("=================================");
            }

        } catch (SQLException e) {
            System.err.println("Database connection failed!");
            System.err.println(e.getMessage());
        }
    }
}
