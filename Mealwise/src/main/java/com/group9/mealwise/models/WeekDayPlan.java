package com.group9.mealwise.models;

/**
 * One row on the weekly planner TableView.
 */
public class WeekDayPlan {

    private final String dayLabel;
    private final String weatherLabel;
    private final String breakfast;
    private final String lunch;
    private final String dinner;

    public WeekDayPlan(String dayLabel, String weatherLabel,
                       String breakfast, String lunch, String dinner) {
        this.dayLabel = dayLabel;
        this.weatherLabel = weatherLabel;
        this.breakfast = breakfast;
        this.lunch = lunch;
        this.dinner = dinner;
    }

    public String getDayLabel() {
        return dayLabel;
    }

    public String getWeatherLabel() {
        return weatherLabel;
    }

    public String getBreakfast() {
        return breakfast;
    }

    public String getLunch() {
        return lunch;
    }

    public String getDinner() {
        return dinner;
    }
}
