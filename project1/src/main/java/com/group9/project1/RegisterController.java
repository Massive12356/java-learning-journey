
package com.group9.project1;

import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class RegisterController {

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField registerUsernameField;
    @FXML private PasswordField registerPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label registerMessageLabel;

    // Registration button
    @FXML private Button registerButton;

    private UserRepository userRepository;
    private String defaultRegisterButtonText;

    @FXML
    private void initialize() {
        // Remember the original button text.
        defaultRegisterButtonText = registerButton.getText();
    }

    private void setLoading(boolean loading) {
        registerButton.setDisable(loading);

        registerButton.setText(
                loading ? "Creating Account..." : defaultRegisterButtonText
        );
    }

    @FXML
    private void registerButtonOnAction() {

        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String username = registerUsernameField.getText().trim();
        String password = registerPasswordField.getText();
        String confirmation = confirmPasswordField.getText();

        // Validate fields.
        if (firstName.isEmpty() || lastName.isEmpty()
                || username.isEmpty() || password.isEmpty()) {
            showMessage("Please complete every field.", false);
            return;
        }

        if (username.length() < 3) {
            showMessage("Username must be at least 3 characters.", false);
            return;
        }

        if (password.length() < 8) {
            showMessage("Password must be at least 8 characters.", false);
            return;
        }

        if (!password.equals(confirmation)) {
            showMessage("Passwords do not match.", false);
            return;
        }

        // Start loading state.
        setLoading(true);

        Task<Boolean> registrationTask = new Task<>() {

            @Override
            protected Boolean call() {

                if (userRepository == null) {
                    userRepository = new UserRepository();
                }

                if (userRepository.usernameExists(username)) {
                    return false;
                }

                String passwordHash =
                        PasswordUtil.hash(password.toCharArray());

                userRepository.registerUser(
                        firstName,
                        lastName,
                        username,
                        passwordHash
                );

                return true;
            }
        };

        registrationTask.setOnSucceeded(event -> {

            // Stop loading.
            setLoading(false);

            if (registrationTask.getValue()) {

                showMessage(
                        "Registration successful! You can now log in.",
                        true
                );

                firstNameField.clear();
                lastNameField.clear();
                registerUsernameField.clear();
                registerPasswordField.clear();
                confirmPasswordField.clear();

            } else {

                showMessage(
                        "That username is already taken.",
                        false
                );
            }
        });

        registrationTask.setOnFailed(event -> {

            // Stop loading even when registration fails.
            setLoading(false);

            Throwable error = registrationTask.getException();

            showMessage(
                    error.getMessage() == null
                            ? "Could not register the user."
                            : error.getMessage(),
                    false
            );
        });

        Thread registrationThread = new Thread(
                registrationTask,
                "mysql-registration-thread"
        );

        registrationThread.setDaemon(true);
        registrationThread.start();
    }

    private void showMessage(String message, boolean successful) {

        registerMessageLabel.setText(message);

        registerMessageLabel.setStyle(
                successful
                        ? "-fx-text-fill: #167a3b;"
                        : "-fx-text-fill: #e11010;"
        );
    }

    @FXML
    private void handleLogin(ActionEvent event) throws IOException {

        Parent root = FXMLLoader.load(
                getClass().getResource("login.fxml")
        );

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        stage.setScene(new Scene(root));
        stage.setTitle("Login Page");
    }
}
