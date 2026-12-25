package com.group9.mealwise;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Application entry point for the JavaFX window.
 * BCS 403 Group 9: Student Meal Planner with Weather-Based Suggestions.
 *
 * MVC reminder:
 * - View  = FXML files
 * - Controller = classes in controllers
 * - Model = User and later Meal / Weather classes
 */
public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        // Load the login screen first. The student must sign in
        // before any meal or weather page is shown.
        FXMLLoader loader = new FXMLLoader(
                HelloApplication.class.getResource(
                        "/com/group9/mealwise/fxml/login-view.fxml"
                )
        );

        Scene scene = new Scene(loader.load(), 1200, 750);

        stage.setTitle("Mealwise - Your Smart Meal Planner");
        stage.setScene(scene);

        stage.setMinWidth(900);
        stage.setMinHeight(600);

        // Open maximised so the dashboard layout has enough room.
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
