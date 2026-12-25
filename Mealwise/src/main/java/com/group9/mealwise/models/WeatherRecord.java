package com.group9.mealwise.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One weather snapshot saved for a student and city.
 * The weather API step will fill this table later.
 */
public class WeatherRecord {

    private int weatherId;
    private int userId;
    private String city;
    private BigDecimal temperature;
    private Integer humidity;
    private BigDecimal windSpeed;
    private String weatherCondition;
    private LocalDateTime fetchedAt;

    // Not stored in MySQL. Used only to show "Feels like" on the dashboard.
    private BigDecimal apparentTemperature;

    public int getWeatherId() {
        return weatherId;
    }

    public void setWeatherId(int weatherId) {
        this.weatherId = weatherId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public BigDecimal getTemperature() {
        return temperature;
    }

    public void setTemperature(BigDecimal temperature) {
        this.temperature = temperature;
    }

    public Integer getHumidity() {
        return humidity;
    }

    public void setHumidity(Integer humidity) {
        this.humidity = humidity;
    }

    public BigDecimal getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(BigDecimal windSpeed) {
        this.windSpeed = windSpeed;
    }

    public String getWeatherCondition() {
        return weatherCondition;
    }

    public void setWeatherCondition(String weatherCondition) {
        this.weatherCondition = weatherCondition;
    }

    public BigDecimal getApparentTemperature() {
        return apparentTemperature;
    }

    public void setApparentTemperature(BigDecimal apparentTemperature) {
        this.apparentTemperature = apparentTemperature;
    }

    public LocalDateTime getFetchedAt() {
        return fetchedAt;
    }

    public void setFetchedAt(LocalDateTime fetchedAt) {
        this.fetchedAt = fetchedAt;
    }

    public String summary() {
        if (temperature == null) {
            return weatherCondition == null ? "Not recorded" : weatherCondition;
        }
        String condition = weatherCondition == null ? "" : " " + weatherCondition;
        return temperature.stripTrailingZeros().toPlainString() + "°C" + condition;
    }
}
