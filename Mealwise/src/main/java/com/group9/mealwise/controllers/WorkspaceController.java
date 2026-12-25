package com.group9.mealwise.controllers;

import com.group9.mealwise.models.MealLog;
import com.group9.mealwise.models.User;
import com.group9.mealwise.models.WeatherRecord;
import com.group9.mealwise.services.WeatherService;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Optional;

/**
 * Shared controller for every page that uses the sidebar:
 * Overview, Weekly planner, Log a meal, Weather suggestions, Meal history.
 *
 * Child controllers inherit the logged-in student and the navigation methods.
 * FXML buttons call methods such as openLogMeal() by name.
 */
public abstract class WorkspaceController {

    // The student who successfully signed in. Passed from page to page.
    protected User currentUser;

    protected final WeatherService weatherService = new WeatherService();

    @FXML
    protected Label studentNameLabel;

    @FXML
    protected Label studentAvatarLabel;

    @FXML
    protected Button locationButton;

    @FXML
    protected Button signOutButton;

    @FXML
    protected Button refreshButton;

    /**
     * Called after the FXML is loaded. Stores the student and
     * fills the sidebar name, initials, and city.
     */
    public void setUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Authenticated user cannot be null.");
        }
        this.currentUser = user;
        applyUserChrome();
        if (refreshButton != null) {
            refreshButton.setTooltip(new Tooltip("Refresh"));
        }
        onUserReady();
    }

    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Child pages override this when they need extra setup,
     * for example showing the city on the Log a meal form.
     */
    protected void onUserReady() {
    }

    /**
     * Top-bar refresh reloads the current page.
     * Pages that fetch weather override this when they need extra work.
     */
    @FXML
    protected void handleRefresh() {
        onRefresh();
    }

    protected void onRefresh() {
        onUserReady();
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
            // Build initials such as AM from "Ama Mensah"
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
        return city.replace(", Ghana", "").trim();
    }

    protected String firstName() {
        String fullName = currentUser.getFullName();
        if (fullName == null || fullName.isBlank()) {
            return "Student";
        }
        return fullName.trim().split("\\s+")[0];
    }

    protected String formatTemperature(BigDecimal value) {
        if (value == null) {
            return "--°C";
        }
        return value.stripTrailingZeros().toPlainString() + "°C";
    }

    protected String formatHumidity(Integer humidity) {
        return humidity == null ? "--" : humidity + "%";
    }

    protected String formatWind(WeatherRecord weather) {
        if (weather == null || weather.getWindSpeed() == null) {
            return "--";
        }
        return weather.getWindSpeed().stripTrailingZeros().toPlainString() + " km/h";
    }

    protected Optional<WeatherRecord> latestSavedWeather() {
        try {
            return weatherService.findLatest(currentUser);
        } catch (Exception exception) {
            exception.printStackTrace();
            return Optional.empty();
        }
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

    protected void openEditMeal(MealLog meal) {
        navigate(stage -> SceneNavigator.openEditMeal(stage, currentUser, meal));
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
        // Ask before leaving so a student does not sign out by accident.
        if (!confirmSignOut()) {
            return;
        }
        navigate(SceneNavigator::openLogin);
    }

    private boolean confirmSignOut() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(signOutButton.getScene().getWindow());
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Sign out");
        dialog.setHeaderText(null);

        Label title = new Label("Sign out of Mealwise?");
        title.getStyleClass().add("dialog-title");

        Label message = new Label("You will need to sign in again to view your meals, planner, and weather suggestions.");
        message.setWrapText(true);
        message.getStyleClass().add("dialog-copy");

        VBox content = new VBox(10, title, message);
        content.setPadding(new Insets(8, 4, 4, 4));
        dialog.getDialogPane().setContent(content);

        ButtonType stayButton = new ButtonType("Stay signed in", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType signOutButtonType = new ButtonType("Sign out", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(stayButton, signOutButtonType);

        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/group9/mealwise/css/dashboard.css").toExternalForm()
        );
        dialog.getDialogPane().getStyleClass().add("sign-out-dialog");

        Button signOut = (Button) dialog.getDialogPane().lookupButton(signOutButtonType);
        signOut.getStyleClass().add("dialog-sign-out-button");
        Button stay = (Button) dialog.getDialogPane().lookupButton(stayButton);
        stay.getStyleClass().add("dialog-stay-button");

        Optional<ButtonType> result = dialog.showAndWait();
        return result.isPresent() && result.get() == signOutButtonType;
    }

    // Finds the current window, then asks SceneNavigator to change the page.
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
