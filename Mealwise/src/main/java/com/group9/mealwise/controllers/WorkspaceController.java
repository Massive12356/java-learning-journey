package com.group9.mealwise.controllers;

import com.group9.mealwise.models.User;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public abstract class WorkspaceController {

    protected User currentUser;

    @FXML
    protected Label studentNameLabel;

    @FXML
    protected Label studentAvatarLabel;

    @FXML
    protected Button locationButton;

    @FXML
    protected Button signOutButton;

    public void setUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Authenticated user cannot be null.");
        }
        this.currentUser = user;
        applyUserChrome();
        onUserReady();
    }

    public User getCurrentUser() {
        return currentUser;
    }

    protected void onUserReady() {
    }

    protected void applyUserChrome() {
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
            String initials = names[0].substring(0, 1).toUpperCase();
            if (names.length > 1) {
                initials += names[names.length - 1].substring(0, 1).toUpperCase();
            }
            studentAvatarLabel.setText(initials);
        }

        if (locationButton != null) {
            locationButton.setText(cityName() + ", Ghana");
        }
    }

    protected String cityName() {
        String city = currentUser == null ? null : currentUser.getCity();
        if (city == null || city.isBlank()) {
            return "Accra";
        }
        return city.trim();
    }

    protected String firstName() {
        String fullName = currentUser.getFullName();
        if (fullName == null || fullName.isBlank()) {
            return "Student";
        }
        return fullName.trim().split("\\s+")[0];
    }

    @FXML
    protected void openOverview() {
        navigate(stage -> SceneNavigator.openDashboard(stage, currentUser));
    }

    @FXML
    protected void openWeeklyPlanner() {
        navigate(stage -> SceneNavigator.openWeeklyPlanner(stage, currentUser));
    }

    @FXML
    protected void openLogMeal() {
        navigate(stage -> SceneNavigator.openLogMeal(stage, currentUser));
    }

    @FXML
    protected void openWeatherSuggestions() {
        navigate(stage -> SceneNavigator.openWeatherSuggestions(stage, currentUser));
    }

    @FXML
    protected void openMealHistory() {
        navigate(stage -> SceneNavigator.openMealHistory(stage, currentUser));
    }

    @FXML
    protected void handleSignOut() {
        navigate(SceneNavigator::openLogin);
    }

    private void navigate(SceneAction action) {
        try {
            Stage stage = (Stage) signOutButton.getScene().getWindow();
            action.open(stage);
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

    @FunctionalInterface
    private interface SceneAction {
        void open(Stage stage) throws IOException;
    }
}
