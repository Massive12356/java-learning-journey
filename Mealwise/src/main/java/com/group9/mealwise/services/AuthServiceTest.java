
package com.group9.mealwise.services;

import com.group9.mealwise.models.User;

import java.sql.SQLException;
import java.util.Optional;

public class AuthServiceTest {

    public static void main(String[] args) {

        AuthService authService = new AuthService();

        // Temporary test credentials
        String email = "mealwise.test@gmail.com";
        String password = "MealwiseTest@2026";

        try {
            System.out.println("Starting Mealwise authentication tests...");

            // 1. Register a user
            User registeredUser = authService.register(
                    "Mealwise Test User",
                    email,
                    password,
                    password,
                    "Accra"
            );

            System.out.println("Registration successful!");
            System.out.println("Generated User ID: " + registeredUser.getUserId());

            // 2. Test correct login credentials
            Optional<User> loginResult =
                    authService.login(email, password);

            if (loginResult.isPresent()) {
                System.out.println("Correct password login: PASSED");
            } else {
                System.out.println("Correct password login: FAILED");
            }

            // 3. Test incorrect password
            Optional<User> wrongPasswordResult =
                    authService.login(email, "WrongPassword123");

            if (wrongPasswordResult.isEmpty()) {
                System.out.println("Incorrect password rejection: PASSED");
            } else {
                System.out.println("Incorrect password rejection: FAILED");
            }

            // 4. Test duplicate registration
            try {
                authService.register(
                        "Another Test User",
                        email,
                        password,
                        password,
                        "Accra"
                );

                System.out.println("Duplicate email rejection: FAILED");

            } catch (IllegalArgumentException exception) {
                System.out.println("Duplicate email rejection: PASSED");
                System.out.println(exception.getMessage());
            }

            System.out.println("Authentication tests completed.");

        } catch (SQLException | IllegalArgumentException exception) {
            System.err.println("Test failed: " + exception.getMessage());
            exception.printStackTrace();
        }
    }
}
