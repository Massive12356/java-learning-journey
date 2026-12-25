package com.group9.mealwise.controllers;

import com.group9.mealwise.models.WeekDayPlan;
import com.group9.mealwise.services.MealService;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;

/**
 * Loads the selected week from weekly_plans, meal_plan_items, and meal_logs.
 * The TableView is required by the Group 9 assignment.
 * Previous / Next / Today only change which Monday-to-Sunday week is shown.
 */
public class WeeklyPlannerController extends WorkspaceController {

    private final MealService mealService = new MealService();
    private LocalDate weekStart = MealService.weekStart(LocalDate.now());

    @FXML
    private Label weekRangeLabel;

    @FXML
    private Label weekMetaLabel;

    @FXML
    private Label plannedCountLabel;

    @FXML
    private Label weekFooterLabel;

    @FXML
    private TableView<WeekDayPlan> weekTable;

    @FXML
    private TableColumn<WeekDayPlan, String> dayColumn;

    @FXML
    private TableColumn<WeekDayPlan, String> weatherColumn;

    @FXML
    private TableColumn<WeekDayPlan, String> breakfastColumn;

    @FXML
    private TableColumn<WeekDayPlan, String> lunchColumn;

    @FXML
    private TableColumn<WeekDayPlan, String> dinnerColumn;

    @FXML
    public void initialize() {
        // PropertyValueFactory reads getDayLabel(), getBreakfast(), and the other getters.
        dayColumn.setCellValueFactory(new PropertyValueFactory<>("dayLabel"));
        weatherColumn.setCellValueFactory(new PropertyValueFactory<>("weatherLabel"));
        breakfastColumn.setCellValueFactory(new PropertyValueFactory<>("breakfast"));
        lunchColumn.setCellValueFactory(new PropertyValueFactory<>("lunch"));
        dinnerColumn.setCellValueFactory(new PropertyValueFactory<>("dinner"));
        weekTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    @Override
    protected void onUserReady() {
        loadWeek();
        refreshWeatherQuietly();
    }

    @Override
    protected void onRefresh() {
        refreshWeatherQuietly();
        loadWeek();
    }

    private void refreshWeatherQuietly() {
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                weatherService.refreshWeather(currentUser);
                return null;
            }
        };
        task.setOnSucceeded(event -> loadWeek());
        task.setOnFailed(event -> task.getException().printStackTrace());
        Thread thread = new Thread(task, "mealwise-weather");
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    private void showPreviousWeek() {
        weekStart = weekStart.minusWeeks(1);
        loadWeek();
    }

    @FXML
    private void showNextWeek() {
        weekStart = weekStart.plusWeeks(1);
        loadWeek();
    }

    @FXML
    private void showCurrentWeek() {
        weekStart = MealService.weekStart(LocalDate.now());
        loadWeek();
    }

    private void loadWeek() {
        LocalDate weekEnd = weekStart.plusDays(6);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);
        int weekNumber = weekStart.get(WeekFields.ISO.weekOfWeekBasedYear());

        weekRangeLabel.setText(weekStart.format(formatter) + " – " + weekEnd.format(formatter));
        weekMetaLabel.setText("Week " + weekNumber + " · " + cityName() + ", Ghana");

        try {
            List<WeekDayPlan> rows = mealService.loadWeek(currentUser, weekStart);
            weekTable.setItems(FXCollections.observableArrayList(rows));
            int planned = mealService.countPlannedThisWeek(currentUser, weekStart);
            plannedCountLabel.setText(planned + " meals planned");
            weekFooterLabel.setText("7 days · 3 meal slots per day · " + planned + " planned meals saved");
        } catch (SQLException exception) {
            exception.printStackTrace();
            weekTable.setItems(FXCollections.observableArrayList());
            plannedCountLabel.setText("Could not load meals");
        }
    }
}
