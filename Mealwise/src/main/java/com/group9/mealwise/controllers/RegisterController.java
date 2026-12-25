
package com.group9.mealwise.controllers;

import com.group9.mealwise.models.User;
import com.group9.mealwise.services.AuthService;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Controller for account creation.
 * AuthService validates the form, hashes the password, and saves the student in MySQL.
 */
public class RegisterController {

    // Form fields
    @FXML
    private TextField fullNameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private TextField cityField;

    // Password visibility
    @FXML
    private TextField visiblePasswordField;

    @FXML
    private Button togglePasswordButton;

    // Registration button and loading indicator
    @FXML
    private Button registerButton;

    @FXML
    private ProgressIndicator registerProgress;

    // Feedback message
    @FXML
    private Label messageLabel;

    private final AuthService authService = new AuthService();

    private boolean passwordVisible = false;

    @FXML
    public void initialize() {

        // Connect password visibility toggle
        togglePasswordButton.setOnAction(
                event -> togglePasswordVisibility()
        );

        // Keep visible password synchronized with password field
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
    // REGISTRATION
    // =========================================

    @FXML
    private void handleRegister() {

        String fullName = fullNameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String city = cityField.getText();

        // Basic frontend validation
        if (isBlank(fullName)
                || isBlank(email)
                || isBlank(password)
                || isBlank(confirmPassword)) {

            showMessage(
                    "Please complete all required fields.",
                    false
            );

            return;
        }

        if (!password.equals(confirmPassword)) {
            showMessage(
                    "Your passwords do not match.",
                    false
            );

            return;
        }

        if (password.length() < 8) {
            showMessage(
                    "Password must contain at least 8 characters.",
                    false
            );

            return;
        }

        // Start loading state
        setLoading(true);

        hideMessage();

        // Run database registration in background
        Task<User> registrationTask = new Task<>() {

            @Override
            protected User call() throws Exception {

                return authService.register(
                        fullName,
                        email,
                        password,
                        confirmPassword,
                        city
                );
            }
        };

        // Registration successful
        registrationTask.setOnSucceeded(event -> {

            setLoading(false);

            User registeredUser = registrationTask.getValue();

            System.out.println(
                    "Mealwise registration successful. User ID: "
                            + registeredUser.getUserId()
            );

            showSuccessAndOpenLogin();
        });

        // Registration failed
        registrationTask.setOnFailed(event -> {

            setLoading(false);

            Throwable error = registrationTask.getException();

            String errorMessage =
                    error != null
                            ? error.getMessage()
                            : "Something went wrong. Please try again.";

            showMessage(errorMessage, false);

            if (error != null) {
                error.printStackTrace();
            }
        });

        Thread registrationThread =
                new Thread(registrationTask);

        registrationThread.setDaemon(true);
        registrationThread.start();
    }

    // =========================================
    // PASSWORD VISIBILITY
    // =========================================

    private void togglePasswordVisibility() {

        passwordVisible = !passwordVisible;

        if (passwordVisible) {

            visiblePasswordField.setText(
                    passwordField.getText()
            );

            passwordField.setVisible(false);
            passwordField.setManaged(false);

            visiblePasswordField.setVisible(true);
            visiblePasswordField.setManaged(true);

            visiblePasswordField.requestFocus();

            togglePasswordButton.setText("◉");

        } else {

            passwordField.setText(
                    visiblePasswordField.getText()
            );

            visiblePasswordField.setVisible(false);
            visiblePasswordField.setManaged(false);

            passwordField.setVisible(true);
            passwordField.setManaged(true);

            passwordField.requestFocus();

            togglePasswordButton.setText("◉");
        }
    }

    // =========================================
    // LOADING STATE
    // =========================================

    private void setLoading(boolean loading) {

        registerButton.setDisable(loading);

        fullNameField.setDisable(loading);
        emailField.setDisable(loading);
        passwordField.setDisable(loading);
        visiblePasswordField.setDisable(loading);
        confirmPasswordField.setDisable(loading);
        cityField.setDisable(loading);

        togglePasswordButton.setDisable(loading);

        registerProgress.setVisible(loading);
        registerProgress.setManaged(loading);

        registerButton.setText(
                loading ? "Creating account..." : "Create account  ›"
        );
    }

    // =========================================
    // SUCCESS MESSAGE AND NAVIGATION
    // =========================================

    private void showSuccessAndOpenLogin() {

        Stage successStage = new Stage();
        Stage owner = (Stage) registerButton
                .getScene()
                .getWindow();

        successStage.initOwner(owner);
        successStage.initModality(Modality.WINDOW_MODAL);
        successStage.initStyle(StageStyle.TRANSPARENT);

        Label successIcon = new Label("✓");
        successIcon.getStyleClass().add("success-icon");

        Label heading = new Label("Account created successfully!");
        heading.getStyleClass().add("success-title");

        Label description = new Label(
                "Your Mealwise account is ready. Sign in to start planning your meals."
        );
        description.getStyleClass().add("success-description");
        description.setWrapText(true);
        description.setTextAlignment(TextAlignment.CENTER);

        Button continueButton = new Button("Continue to sign in");
        continueButton.getStyleClass().add("primary-auth-button");
        continueButton.setMaxWidth(Double.MAX_VALUE);
        continueButton.setOnAction(event -> successStage.close());

        VBox dialogContent = new VBox(
                14,
                successIcon,
                heading,
                description,
                continueButton
        );
        dialogContent.setAlignment(Pos.CENTER);
        dialogContent.setPadding(new Insets(34, 32, 30, 32));
        dialogContent.getStyleClass().add("success-dialog");

        StackPane dialogRoot = new StackPane(dialogContent);
        dialogRoot.getStyleClass().add("success-dialog-root");

        Scene scene = new Scene(dialogRoot);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(
                getClass().getResource(
                        "/com/group9/mealwise/css/register.css"
                ).toExternalForm()
        );

        successStage.setScene(scene);
        successStage.setResizable(false);
        successStage.sizeToScene();
        successStage.centerOnScreen();
        successStage.showAndWait();

        openLogin();
    }

    // =========================================
    // NAVIGATION TO LOGIN
    // =========================================

    @FXML
    private void openLogin() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/group9/mealwise/fxml/login-view.fxml"
                    )
            );

            Parent root = loader.load();

            Scene scene = new Scene(root);

            Stage stage = (Stage) registerButton
                    .getScene()
                    .getWindow();

            stage.setScene(scene);

            stage.setTitle("Mealwise | Sign In");

            stage.centerOnScreen();

        } catch (IOException exception) {

            exception.printStackTrace();

            showMessage(
                    "Unable to open the login screen. Please try again.",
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

        messageLabel.setVisible(false);
        messageLabel.setManaged(false);
        messageLabel.setText("");
    }

    private boolean isBlank(String value) {

        return value == null || value.trim().isEmpty();
    }
}
