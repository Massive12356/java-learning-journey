package com.group9.mealwise.controllers;

import com.group9.mealwise.models.User;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

final class SceneNavigator {

    private SceneNavigator() {
    }

    static void openDashboard(Stage stage, User user) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                SceneNavigator.class.getResource(
                        "/com/group9/mealwise/fxml/dashboard-view.fxml"
                )
        );
        Parent root = loader.load();
        DashboardController controller = loader.getController();
        controller.setUser(user);
        switchScene(stage, root, "Mealwise | Dashboard");
    }

    static void openLogMeal(Stage stage, User user) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                SceneNavigator.class.getResource(
                        "/com/group9/mealwise/fxml/log-meal-view.fxml"
                )
        );
        Parent root = loader.load();
        LogMealController controller = loader.getController();
        controller.setUser(user);
        switchScene(stage, root, "Mealwise | Log a meal");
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
