package com.group9.mealwise.controllers;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DashboardController extends WorkspaceController {

    @FXML
    private Label welcomeHeadingLabel;

    @FXML
    private Label dashboardDateLabel;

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

    @Override
    protected void onUserReady() {
        if (welcomeHeadingLabel != null) {
            welcomeHeadingLabel.setText(greetingPrefix() + ", " + firstName() + ".");
        }

        if (dashboardDateLabel != null) {
            String formattedDate = LocalDate.now()
                    .format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.ENGLISH))
                    .toUpperCase();
            dashboardDateLabel.setText(formattedDate);
        }

        System.out.println("Dashboard initialized for: " + currentUser.getFullName());
        System.out.println("Authenticated Student ID: " + currentUser.getUserId());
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
        SceneNavigator.switchScene(stage, root, title);
    }
}
