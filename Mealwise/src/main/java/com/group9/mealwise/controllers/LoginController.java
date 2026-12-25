
package com.group9.mealwise.controllers;

import com.group9.mealwise.models.User;
import com.group9.mealwise.services.AuthService;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import com.group9.mealwise.controllers.DashboardController;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Controller for the login screen.
 * It checks the email and password with AuthService, then opens the dashboard.
 */
public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField visiblePasswordField;

    @FXML
    private Button togglePasswordButton;

    @FXML
    private CheckBox rememberMeCheckBox;

    @FXML
    private Button loginButton;

    @FXML
    private ProgressIndicator loginProgress;

    @FXML
    private Label messageLabel;

    private final AuthService authService = new AuthService();

    private boolean passwordVisible = false;

    @FXML
    public void initialize() {

        togglePasswordButton.setOnAction(
                event -> togglePasswordVisibility()
        );

        passwordField.textProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (passwordVisible) {
                        visiblePasswordField.setText(newValue);
                    }
                }
        );

        visiblePasswordField.textProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (passwordVisible) {
                        passwordField.setText(newValue);
                    }
                }
        );
    }

    // =========================================
    // LOGIN
    // =========================================

    @FXML
    private void handleLogin() {

        String email = emailField.getText();
        String password = passwordVisible
                ? visiblePasswordField.getText()
                : passwordField.getText();

        if (isBlank(email) || isBlank(password)) {
            showMessage(
                    "Please enter your email address and password.",
                    false
            );
            return;
        }

        hideMessage();
        setLoading(true);

        // Run the database login off the JavaFX thread so the window does not freeze.
        Task<Optional<User>> loginTask = new Task<>() {

            @Override
            protected Optional<User> call() throws SQLException {

                return authService.login(email, password);
            }
        };

        loginTask.setOnSucceeded(event -> {

            setLoading(false);

            Optional<User> result = loginTask.getValue();

            if (result.isPresent()) {

                User authenticatedUser = result.get();

                System.out.println(
                        "Login successful. User ID: "
                                + authenticatedUser.getUserId()
                );

                // Next: save the authenticated user in SessionManager
                openDashboard(authenticatedUser);

            } else {

                showMessage(
                        "Incorrect email address or password.",
                        false
                );
            }
        });

        loginTask.setOnFailed(event -> {

            setLoading(false);

            Throwable error = loginTask.getException();

            if (error != null) {
                error.printStackTrace();
            }

            showMessage(
                    "Unable to sign in. Please check your connection and try again.",
                    false
            );
        });

        Thread loginThread = new Thread(loginTask);
        loginThread.setDaemon(true);
        loginThread.start();
    }

    // =========================================
    // PASSWORD VISIBILITY
    // =========================================

    private void togglePasswordVisibility() {

        passwordVisible = !passwordVisible;

        if (passwordVisible) {

            visiblePasswordField.setText(passwordField.getText());

            passwordField.setVisible(false);
            passwordField.setManaged(false);

            visiblePasswordField.setVisible(true);
            visiblePasswordField.setManaged(true);

            visiblePasswordField.requestFocus();

        } else {

            passwordField.setText(visiblePasswordField.getText());

            visiblePasswordField.setVisible(false);
            visiblePasswordField.setManaged(false);

            passwordField.setVisible(true);
            passwordField.setManaged(true);

            passwordField.requestFocus();
        }
    }

    // =========================================
    // LOADING STATE
    // =========================================

    private void setLoading(boolean loading) {

        loginButton.setDisable(loading);
        emailField.setDisable(loading);
        passwordField.setDisable(loading);
        visiblePasswordField.setDisable(loading);
        togglePasswordButton.setDisable(loading);
        rememberMeCheckBox.setDisable(loading);

        loginProgress.setVisible(loading);
        loginProgress.setManaged(loading);

        loginButton.setText(
                loading ? "Signing in..." : "Sign in  ›"
        );
    }

    // =========================================
    // DASHBOARD NAVIGATION
    // =========================================


    private void openDashboard(User user) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/group9/mealwise/fxml/dashboard-view.fxml"
                    )
            );

            Parent root = loader.load();

            // Pass the authenticated student to the dashboard
            DashboardController dashboardController = loader.getController();
            dashboardController.setUser(user);

            Stage stage = (Stage) loginButton
                    .getScene()
                    .getWindow();

            DashboardController.switchScene(
                    stage,
                    root,
                    "Mealwise | Dashboard"
            );

        } catch (IOException exception) {

            exception.printStackTrace();

            showMessage(
                    "Login successful, but the dashboard could not be opened.",
                    false
            );
        }
    }


    // =========================================
    // REGISTRATION NAVIGATION
    // =========================================

    @FXML
    private void openRegister() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/group9/mealwise/fxml/register-view.fxml"
                    )
            );

            Parent root = loader.load();

            Stage stage = (Stage) loginButton
                    .getScene()
                    .getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Mealwise | Create Account");
            stage.centerOnScreen();

        } catch (IOException exception) {

            exception.printStackTrace();

            showMessage(
                    "Unable to open the registration screen.",
                    false
            );
        }
    }

    // =========================================
    // MESSAGE HANDLING
    // =========================================

    private void showMessage(String message, boolean success) {

        messageLabel.setText(message);

        messageLabel.setStyle(
                success
                        ? "-fx-text-fill: #287A45;"
                        : "-fx-text-fill: #B83A35;"
        );

        messageLabel.setVisible(true);
        messageLabel.setManaged(true);
    }

    private void hideMessage() {

        messageLabel.setText("");
        messageLabel.setVisible(false);
        messageLabel.setManaged(false);
    }

    private boolean isBlank(String value) {

        return value == null || value.trim().isEmpty();
    }
}
