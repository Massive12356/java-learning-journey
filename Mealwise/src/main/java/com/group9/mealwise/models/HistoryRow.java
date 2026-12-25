package com.group9.mealwise.models;

/**
 * One row on the meal history TableView.
 * photoLabel is Yes when meal_logs.image_path has a saved photo.
 */
public class HistoryRow {

    private final int mealId;
    private final String dateLabel;
    private final String mealType;
    private final String mealName;
    private final String city;
    private final String weatherLabel;
    private final String statusLabel;
    private final String photoLabel;

    public HistoryRow(int mealId, String dateLabel, String mealType, String mealName,
                      String city, String weatherLabel, String statusLabel,
                      String photoLabel) {
        this.mealId = mealId;
        this.dateLabel = dateLabel;
        this.mealType = mealType;
        this.mealName = mealName;
        this.city = city;
        this.weatherLabel = weatherLabel;
        this.statusLabel = statusLabel;
        this.photoLabel = photoLabel;
    }

    public int getMealId() {
        return mealId;
    }

    public String getDateLabel() {
        return dateLabel;
    }

    public String getMealType() {
        return mealType;
    }

    public String getMealName() {
        return mealName;
    }

    public String getCity() {
        return city;
    }

    public String getWeatherLabel() {
        return weatherLabel;
    }

    public String getStatusLabel() {
        return statusLabel;
    }

    public String getPhotoLabel() {
        return photoLabel;
    }
}
