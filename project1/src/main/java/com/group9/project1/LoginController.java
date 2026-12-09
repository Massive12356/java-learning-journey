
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

public class LoginController {

    @FXML private TextField usernameTextField;
    @FXML private PasswordField enterPasswordField;
    @FXML private Label loginMessageLabel;

    // Login button
    @FXML private Button loginButton;

    private UserRepository userRepository;
    private String defaultLoginButtonText;

    @FXML
    private void initialize() {
        // Remember the original button text.
        defaultLoginButtonText = loginButton.getText();
    }

    private void setLoading(boolean loading) {

        loginButton.setDisable(loading);

        loginButton.setText(
                loading ? "Signing In..." : defaultLoginButtonText
        );
    }

    @FXML
    private void loginButtonOnAction() {

        String username = usernameTextField.getText().trim();
        String password = enterPasswordField.getText();

        if (username.isEmpty() || password.isEmpty()) {

            showMessage(
                    "Please enter both username and password.",
                    false
            );

            return;
        }

        // Start loading state.
        setLoading(true);

        Task<User> loginTask = new Task<>() {

            @Override
            protected User call() {

                if (userRepository == null) {
                    userRepository = new UserRepository();
                }

                User user = userRepository.findByUsername(username);

                if (user != null &&
                        PasswordUtil.verify(
                                password.toCharArray(),
                                user.passwordHash()
                        )) {

                    return user;
                }

                return null;
            }
        };

        loginTask.setOnSucceeded(event -> {

            // Stop loading.
            setLoading(false);

            User user = loginTask.getValue();

            if (user == null) {

                showMessage(
                        "Invalid username or password.",
                        false
                );

            } else {

                showMessage(
                        "Welcome, " + user.firstName() + "!",
                        true
                );

                enterPasswordField.clear();
            }
        });

        loginTask.setOnFailed(event -> {

            // Stop loading even when login fails.
            setLoading(false);

            Throwable error = loginTask.getException();

            showMessage(
                    error.getMessage() == null
                            ? "Could not connect to MySQL."
                            : error.getMessage(),
                    false
            );
        });

        Thread loginThread = new Thread(
                loginTask,
                "mysql-login-thread"
        );

        loginThread.setDaemon(true);
        loginThread.start();
    }

    private void showMessage(String message, boolean successful) {

        loginMessageLabel.setText(message);

        loginMessageLabel.setStyle(
                successful
                        ? "-fx-text-fill: #167a3b;"
                        : "-fx-text-fill: #e11010;"
        );
    }

    @FXML
    private void handleSignUp(ActionEvent event) throws IOException {

        Parent root = FXMLLoader.load(
                getClass().getResource("register.fxml")
        );

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        stage.setScene(new Scene(root));
        stage.setTitle("Registration Page");
    }
}
