package com.group9.mealwise.controllers;

import com.group9.mealwise.models.User;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DashboardController {

    private User currentUser;

    @FXML
    private Label studentNameLabel;

    @FXML
    private Label studentAvatarLabel;

    @FXML
    private Label welcomeHeadingLabel;

    @FXML
    private Label dashboardDateLabel;

    @FXML
    private Button locationButton;

    @FXML
    private Button signOutButton;

    @FXML
    private ImageView suggestionImageView;

    @FXML
    private ImageView breakfastImageView;

    @FXML
    private ImageView lunchImageView;

    @FXML
    private ImageView dinnerImageView;

    @FXML
    public void initialize() {
        constrainImage(suggestionImageView);
        constrainImage(breakfastImageView);
        constrainImage(lunchImageView);
        constrainImage(dinnerImageView);
        System.out.println("Mealwise dashboard loaded.");
    }

    public void setUser(User user) {

        if (user == null) {
            throw new IllegalArgumentException(
                    "Authenticated user cannot be null."
            );
        }

        this.currentUser = user;
        initializeDashboard();
    }

    private void initializeDashboard() {

        String fullName = currentUser.getFullName();

        if (fullName == null || fullName.isBlank()) {
            fullName = "Student";
        }

        fullName = fullName.trim();

        String[] names = fullName.split("\\s+");

        if (studentNameLabel != null) {
            studentNameLabel.setText(fullName);
        }

        if (studentAvatarLabel != null) {

            String initials = names[0]
                    .substring(0, 1)
                    .toUpperCase();

            if (names.length > 1) {
                initials += names[names.length - 1]
                        .substring(0, 1)
                        .toUpperCase();
            }

            studentAvatarLabel.setText(initials);
        }

        if (welcomeHeadingLabel != null) {
            welcomeHeadingLabel.setText(
                    greetingPrefix() + ", " + names[0] + "."
            );
        }

        if (dashboardDateLabel != null) {

            String formattedDate = LocalDate.now()
                    .format(
                            DateTimeFormatter.ofPattern(
                                    "EEEE, dd MMMM yyyy",
                                    Locale.ENGLISH
                            )
                    )
                    .toUpperCase();

            dashboardDateLabel.setText(formattedDate);
        }

        if (locationButton != null) {
            String city = currentUser.getCity();
            if (city == null || city.isBlank()) {
                city = "Accra";
            }
            locationButton.setText(city.trim() + ", Ghana");
        }

        System.out.println(
                "Dashboard initialized for: " + fullName
        );

        System.out.println(
                "Authenticated Student ID: "
                        + currentUser.getUserId()
        );
    }

    @FXML
    private void handleSignOut() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/group9/mealwise/fxml/login-view.fxml"
                    )
            );

            Parent root = loader.load();
            Stage stage = (Stage) signOutButton.getScene().getWindow();
            switchScene(stage, root, "Mealwise - Your Smart Meal Planner");

        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    private void constrainImage(ImageView imageView) {
        if (imageView == null) {
            return;
        }
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.setFitWidth(imageView.getFitWidth());
        imageView.setFitHeight(imageView.getFitHeight());
    }

    private String greetingPrefix() {
        int hour = LocalTime.now().getHour();
        if (hour < 12) {
            return "Good morning";
        }
        if (hour < 17) {
            return "Good afternoon";
        }
        return "Good evening";
    }

    static void switchScene(Stage stage, Parent root, String title) {
        boolean maximized = stage.isMaximized();
        double width = stage.getScene() != null ? stage.getScene().getWidth() : 1280;
        double height = stage.getScene() != null ? stage.getScene().getHeight() : 800;

        if (width < 900) {
            width = 1280;
        }
        if (height < 600) {
            height = 800;
        }

        Scene scene = new Scene(root, width, height);
        stage.setScene(scene);
        stage.setTitle(title);
        stage.setMaximized(maximized);
    }
}
