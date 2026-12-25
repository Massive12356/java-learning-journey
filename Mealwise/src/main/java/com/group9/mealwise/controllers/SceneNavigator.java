package com.group9.mealwise.controllers;

import com.group9.mealwise.models.MealLog;
import com.group9.mealwise.models.User;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Helper that loads an FXML page and puts it on the current window.
 * Keeping navigation here stops every controller from repeating
 * the same FXMLLoader code.
 */
final class SceneNavigator {

    private SceneNavigator() {
    }

    static void openDashboard(Stage stage, User user) throws IOException {
        openWorkspace(stage, user, "/com/group9/mealwise/fxml/dashboard-view.fxml", "Mealwise | Dashboard");
    }

    static void openWeeklyPlanner(Stage stage, User user) throws IOException {
        openWorkspace(stage, user, "/com/group9/mealwise/fxml/weekly-planner-view.fxml", "Mealwise | Weekly planner");
    }

    static void openLogMeal(Stage stage, User user) throws IOException {
        openWorkspace(stage, user, "/com/group9/mealwise/fxml/log-meal-view.fxml", "Mealwise | Log a meal");
    }

    static void openEditMeal(Stage stage, User user, MealLog meal) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                SceneNavigator.class.getResource("/com/group9/mealwise/fxml/log-meal-view.fxml")
        );
        Parent root = loader.load();
        LogMealController controller = loader.getController();
        controller.startEdit(meal);
        controller.setUser(user);
        switchScene(stage, root, "Mealwise | Edit meal");
    }

    static void openWeatherSuggestions(Stage stage, User user) throws IOException {
        openWorkspace(stage, user, "/com/group9/mealwise/fxml/weather-suggestions-view.fxml", "Mealwise | Weather suggestions");
    }

    static void openMealHistory(Stage stage, User user) throws IOException {
        openWorkspace(stage, user, "/com/group9/mealwise/fxml/meal-history-view.fxml", "Mealwise | Meal history");
    }

    static void openLogin(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                SceneNavigator.class.getResource(
                        "/com/group9/mealwise/fxml/login-view.fxml"
                )
        );
        Parent root = loader.load();
        switchScene(stage, root, "Mealwise - Your Smart Meal Planner");
    }

    /**
     * Replaces the current scene but keeps the window size
     * and maximised state, so the layout does not jump.
     */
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

    // Loads the FXML, gives the controller the logged-in student, then shows the page.
    private static void openWorkspace(Stage stage, User user, String fxml, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(SceneNavigator.class.getResource(fxml));
        Parent root = loader.load();
        WorkspaceController controller = loader.getController();
        controller.setUser(user);
        switchScene(stage, root, title);
    }
}
