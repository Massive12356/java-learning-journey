
package com.group9.mealwise.repositories;

import com.group9.mealwise.utils.DatabaseConfig;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseTest {

    public static void testDatabase() {

        String query = "SHOW TABLES";

        try (
                Connection connection = DatabaseConfig.getConnection();
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(query)
        ) {

            System.out.println("\n===== MEALWISE DATABASE TABLES =====");

            while (resultSet.next()) {
                System.out.println(resultSet.getString(1));
            }

            System.out.println("====================================");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
