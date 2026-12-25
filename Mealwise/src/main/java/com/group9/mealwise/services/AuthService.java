
package com.group9.mealwise.services;

import com.group9.mealwise.models.User;
import com.group9.mealwise.repositories.UserRepository;
import com.group9.mealwise.utils.PasswordUtil;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Authentication rules for Group 9:
 * register a student, hash the password, and check login details.
 * Controllers call this class instead of writing SQL themselves.
 */
public class AuthService {

    private final UserRepository userRepository;

    public AuthService() {
        this.userRepository = new UserRepository();
    }

    // Register a new user
    public User register(
            String fullName,
            String email,
            String password,
            String confirmPassword,
            String city
    ) throws SQLException {

        // Validate required fields
        if (isBlank(fullName) || isBlank(email)
                || isBlank(password) || isBlank(confirmPassword)) {
            throw new IllegalArgumentException(
                    "Please complete all required fields."
            );
        }

        // Store emails in lowercase so login is not case-sensitive.
        String normalizedEmail = email.trim().toLowerCase();

        if (!normalizedEmail.matches(
                "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
        )) {
            throw new IllegalArgumentException(
                    "Please enter a valid email address."
            );
        }


        // Validate password length
        if (password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        // Confirm passwords match
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException(
                    "Passwords do not match."
            );
        }

        // Check for duplicate email
        if (userRepository.emailExists(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "An account with this email already exists."
            );
        }

        // Hash password before storing it
        String hashedPassword = PasswordUtil.hashPassword(password);

        // Create user object
        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(hashedPassword);
        user.setCity(isBlank(city) ? "Accra" : city.trim());

        // Save user in MySQL
        try {
            return userRepository.registerUser(user);
        } catch (SQLException exception) {
            // Handle concurrent duplicate registration attempts
            if ("23000".equals(exception.getSQLState())) {
                throw new IllegalArgumentException(
                        "An account with this email already exists."
                );
            }

            throw exception;
        }
    }

    // Authenticate an existing user
    public Optional<User> login(String email, String password)
            throws SQLException {

        if (isBlank(email) || isBlank(password)) {
            throw new IllegalArgumentException(
                    "Email and password are required."
            );
        }

        String normalizedEmail = email.trim().toLowerCase();

        Optional<User> userOptional =
                userRepository.findUserByEmail(normalizedEmail);

        if (userOptional.isEmpty()) {
            return Optional.empty();
        }

        User user = userOptional.get();

        boolean passwordMatches = PasswordUtil.verifyPassword(
                password,
                user.getPasswordHash()
        );

        return passwordMatches
                ? Optional.of(user)
                : Optional.empty();
    }

    // Helper method for checking empty fields
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
