package com.group9.mealwise.controllers;

import com.group9.mealwise.models.WeatherRecord;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.Optional;

/**
 * Controller for Weather suggestions.
 * Group 9 rule:
 * - hot weather  -> suggest light meals
 * - cold weather -> suggest warm meals
 *
 * This page shows live weather and that rule.
 * It does not invent sample breakfast, lunch, or dinner names.
 */
public class WeatherSuggestionsController extends WorkspaceController {

    @FXML
    private VBox hotConditionCard;

    @FXML
    private VBox coolConditionCard;

    @FXML
    private Label suggestionSectionTitleLabel;

    @FXML
    private Label suggestionSectionCopyLabel;

    @FXML
    private Label weatherSummaryTagLabel;

    @FXML
    private Label weatherFooterLabel;

    @FXML
    private VBox suggestionsEmptyState;

    @FXML
    private Label suggestionsEmptyTitleLabel;

    @FXML
    private Label suggestionsEmptyCopyLabel;

    @FXML
    private Button suggestionsEmptyButton;

    @Override
    protected void onUserReady() {
        showLoadingState();
        showSavedWeather();
        fetchLiveWeather();
    }

    @Override
    protected void onRefresh() {
        fetchLiveWeather();
    }

    private void showSavedWeather() {
        latestSavedWeather().ifPresent(this::applyWeather);
    }

    private void fetchLiveWeather() {
        if (refreshButton != null) {
            refreshButton.setDisable(true);
        }
        weatherSummaryTagLabel.setText("Updating");

        Task<WeatherRecord> task = new Task<>() {
            @Override
            protected WeatherRecord call() throws Exception {
                return weatherService.refreshWeather(currentUser);
            }
        };

        task.setOnSucceeded(event -> {
            applyWeather(task.getValue());
            if (refreshButton != null) {
                refreshButton.setDisable(false);
            }
        });
        task.setOnFailed(event -> {
            task.getException().printStackTrace();
            Optional<WeatherRecord> saved = latestSavedWeather();
            if (saved.isPresent()) {
                applyWeather(saved.get());
            } else {
                weatherSummaryTagLabel.setText("Unavailable");
                suggestionSectionCopyLabel.setText("Could not load live weather. Check your internet connection.");
                showEmptyState(
                        "Weather unavailable",
                        "Live weather could not be loaded, so there is no suggestion for today.",
                        false
                );
            }
            if (refreshButton != null) {
                refreshButton.setDisable(false);
            }
        });

        Thread thread = new Thread(task, "mealwise-weather");
        thread.setDaemon(true);
        thread.start();
    }

    private void applyWeather(WeatherRecord weather) {
        boolean hot = weatherService.isHot(weather);
        hotConditionCard.getStyleClass().remove("active-condition");
        coolConditionCard.getStyleClass().remove("active-condition");
        if (hot) {
            hotConditionCard.getStyleClass().add("active-condition");
            suggestionSectionTitleLabel.setText("Suggestion for a warm day");
            showEmptyState(
                    "Choose a light meal",
                    "It's warm in " + weather.getCity() + ". Log the light meal you actually plan to eat.",
                    true
            );
        } else {
            coolConditionCard.getStyleClass().add("active-condition");
            suggestionSectionTitleLabel.setText("Suggestion for a cool day");
            showEmptyState(
                    "Choose a warm meal",
                    "It's cool in " + weather.getCity() + ". Log the warm meal you actually plan to eat.",
                    true
            );
        }

        weatherSummaryTagLabel.setText(weather.summary() + " · " + weather.getCity());
        suggestionSectionCopyLabel.setText(weatherService.suggestionDescription(weather));
        weatherFooterLabel.setText("Live weather from Open-Meteo");
    }

    private void showLoadingState() {
        weatherSummaryTagLabel.setText("Loading");
        suggestionSectionTitleLabel.setText("Meal ideas");
        suggestionSectionCopyLabel.setText("Fetching live weather for your city.");
        showEmptyState(
                "Checking today's weather",
                "Live weather will decide whether today calls for a light meal or a warm meal.",
                false
        );
    }

    private void showEmptyState(String title, String copy, boolean showLogButton) {
        suggestionsEmptyTitleLabel.setText(title);
        suggestionsEmptyCopyLabel.setText(copy);
        suggestionsEmptyButton.setVisible(showLogButton);
        suggestionsEmptyButton.setManaged(showLogButton);
        suggestionsEmptyState.setVisible(true);
        suggestionsEmptyState.setManaged(true);
    }
}
