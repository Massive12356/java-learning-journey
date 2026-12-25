package com.group9.mealwise.controllers;

import com.group9.mealwise.models.MealLog;
import com.group9.mealwise.models.WeatherRecord;
import com.group9.mealwise.services.MealService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Controller for the Overview page.
 * Meal cards and stats come from MySQL.
 * Weather numbers come from Open-Meteo and are saved in weather_records.
 */
public class DashboardController extends WorkspaceController {

    private final MealService mealService = new MealService();

    // Default pictures from FXML. Used when a meal has no uploaded photo.
    private Image breakfastDefaultImage;
    private Image lunchDefaultImage;
    private Image dinnerDefaultImage;

    @FXML
    private Label welcomeHeadingLabel;

    @FXML
    private Label dashboardDateLabel;

    @FXML
    private Label plannedStatLabel;

    @FXML
    private Label loggedTodayStatLabel;

    @FXML
    private Label totalLoggedStatLabel;

    @FXML
    private Label breakfastNameLabel;

    @FXML
    private Label breakfastNoteLabel;

    @FXML
    private Label breakfastTimeLabel;

    @FXML
    private Label breakfastStatusLabel;

    @FXML
    private Label lunchNameLabel;

    @FXML
    private Label lunchNoteLabel;

    @FXML
    private Label lunchTimeLabel;

    @FXML
    private Label lunchStatusLabel;

    @FXML
    private Label dinnerNameLabel;

    @FXML
    private Label dinnerNoteLabel;

    @FXML
    private Label dinnerTimeLabel;

    @FXML
    private Label dinnerStatusLabel;

    @FXML
    private Label suggestionHeadingLabel;

    @FXML
    private Label suggestionDescriptionLabel;

    @FXML
    private Label weatherBadgeLabel;

    @FXML
    private Label temperatureLabel;

    @FXML
    private Label weatherConditionLabel;

    @FXML
    private Label feelsLikeLabel;

    @FXML
    private Label humidityLabel;

    @FXML
    private Label windLabel;

    @FXML
    private StackPane suggestionImageArea;

    @FXML
    private ImageView suggestionImageView;

    @FXML
    private VBox mealPlanEmptyState;

    @FXML
    private HBox mealCardsRow;

    @FXML
    private VBox breakfastCard;

    @FXML
    private VBox lunchCard;

    @FXML
    private VBox dinnerCard;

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
        breakfastDefaultImage = breakfastImageView == null ? null : breakfastImageView.getImage();
        lunchDefaultImage = lunchImageView == null ? null : lunchImageView.getImage();
        dinnerDefaultImage = dinnerImageView == null ? null : dinnerImageView.getImage();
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

        loadMealSummary();
        showSavedWeather();
        fetchLiveWeather();

        System.out.println("Dashboard initialized for: " + currentUser.getFullName());
        System.out.println("Authenticated Student ID: " + currentUser.getUserId());
    }

    @Override
    protected void onRefresh() {
        loadMealSummary();
        fetchLiveWeather();
    }

    private void loadMealSummary() {
        try {
            LocalDate today = LocalDate.now();
            List<MealLog> todayMeals = mealService.loadMealsForDate(currentUser, today);
            boolean breakfast = fillMealCard("Breakfast", todayMeals, breakfastCard, breakfastNameLabel, breakfastNoteLabel,
                    breakfastTimeLabel, breakfastStatusLabel, breakfastImageView, breakfastDefaultImage);
            boolean lunch = fillMealCard("Lunch", todayMeals, lunchCard, lunchNameLabel, lunchNoteLabel,
                    lunchTimeLabel, lunchStatusLabel, lunchImageView, lunchDefaultImage);
            boolean dinner = fillMealCard("Dinner", todayMeals, dinnerCard, dinnerNameLabel, dinnerNoteLabel,
                    dinnerTimeLabel, dinnerStatusLabel, dinnerImageView, dinnerDefaultImage);
            showTodayMeals(breakfast || lunch || dinner);

            int planned = mealService.countPlannedThisWeek(
                    currentUser, MealService.weekStart(today)
            );
            plannedStatLabel.setText(planned + " / 21");
            loggedTodayStatLabel.setText(mealService.countLoggedToday(currentUser) + " / 3");
            totalLoggedStatLabel.setText(String.valueOf(mealService.countLoggedTotal(currentUser)));
        } catch (SQLException exception) {
            exception.printStackTrace();
        }
    }

    private void showSavedWeather() {
        latestSavedWeather().ifPresent(this::applyWeather);
    }

    /**
     * Fetches weather off the JavaFX thread so the window does not freeze.
     * Task.setOnSucceeded runs back on the JavaFX thread and updates the labels.
     */
    private void fetchLiveWeather() {
        if (refreshButton != null) {
            refreshButton.setDisable(true);
        }
        if (weatherBadgeLabel != null) {
            weatherBadgeLabel.setText("Updating");
        }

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
                weatherBadgeLabel.setText("Saved");
            } else {
                weatherBadgeLabel.setText("Unavailable");
                weatherConditionLabel.setText("Could not load live weather");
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
        temperatureLabel.setText(formatTemperature(weather.getTemperature()));
        weatherConditionLabel.setText(weather.getWeatherCondition() + "  ·  " + weather.getCity());
        BigDecimal feelsLike = weather.getApparentTemperature() != null
                ? weather.getApparentTemperature()
                : weather.getTemperature();
        feelsLikeLabel.setText(formatTemperature(feelsLike));
        humidityLabel.setText(formatHumidity(weather.getHumidity()));
        windLabel.setText(formatWind(weather));
        weatherBadgeLabel.setText("Live");
        suggestionHeadingLabel.setText(weatherService.suggestionHeading(weather));
        suggestionDescriptionLabel.setText(weatherService.suggestionDescription(weather));
        suggestionImageArea.setVisible(true);
        suggestionImageArea.setManaged(true);
    }

    private void showTodayMeals(boolean hasMeals) {
        if (mealCardsRow != null) {
            mealCardsRow.setVisible(hasMeals);
            mealCardsRow.setManaged(hasMeals);
        }
        if (mealPlanEmptyState != null) {
            mealPlanEmptyState.setVisible(!hasMeals);
            mealPlanEmptyState.setManaged(!hasMeals);
        }
    }

    /**
     * A meal card is shown only when that meal exists for today.
     * Missing breakfast, lunch, or dinner cards are hidden.
     */
    private boolean fillMealCard(String mealType, List<MealLog> meals, VBox card,
                              Label nameLabel, Label noteLabel,
                              Label timeLabel, Label statusLabel,
                              ImageView imageView, Image defaultImage) {
        MealLog match = meals.stream()
                .filter(meal -> mealType.equals(meal.getMealType()))
                .findFirst()
                .orElse(null);

        if (match == null) {
            setCardVisible(card, false);
            return false;
        }

        setCardVisible(card, true);

        nameLabel.setText(match.getMealName());
        noteLabel.setText(match.getNotes() == null || match.getNotes().isBlank()
                ? mealType + " saved for today."
                : match.getNotes());
        timeLabel.setText(match.getMealTime() == null
                ? "--"
                : match.getMealTime().format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)));
        statusLabel.setText(match.displayStatus());
        if ("Logged".equals(match.displayStatus())) {
            statusLabel.getStyleClass().setAll("meal-status", "logged-status");
        } else {
            statusLabel.getStyleClass().setAll("meal-status", "planned-status");
        }
        showMealImage(imageView, true);
        showUploadedOrDefaultPhoto(imageView, match, defaultImage);
        return true;
    }

    private void setCardVisible(VBox card, boolean visible) {
        if (card == null) {
            return;
        }
        card.setVisible(visible);
        card.setManaged(visible);
    }

    /**
     * If the student uploaded a photo, show that file.
     * Otherwise keep the default breakfast, lunch, or dinner picture.
     */
    private void showUploadedOrDefaultPhoto(ImageView imageView, MealLog meal, Image defaultImage) {
        if (imageView == null) {
            return;
        }
        if (meal.hasImage()) {
            Path photo = Path.of(meal.getImagePath());
            if (Files.exists(photo)) {
                imageView.setImage(new Image(photo.toUri().toString()));
                return;
            }
        }
        if (defaultImage != null) {
            imageView.setImage(defaultImage);
        }
    }

    private void showMealImage(ImageView imageView, boolean visible) {
        if (imageView == null) {
            return;
        }
        imageView.setVisible(visible);
        imageView.setManaged(visible);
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
