package com.group9.mealwise.repositories;

import com.group9.mealwise.models.WeatherRecord;
import com.group9.mealwise.utils.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.Optional;

/**
 * JDBC access for weather_records.
 * WeatherService will call save() after the API is connected.
 */
public class WeatherRecordRepository {

    public WeatherRecord save(WeatherRecord record) throws SQLException {
        String sql = """
                INSERT INTO weather_records
                    (user_id, city, temperature, humidity, wind_speed, weather_condition)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, record.getUserId());
            statement.setString(2, record.getCity());
            statement.setBigDecimal(3, record.getTemperature());
            if (record.getHumidity() == null) {
                statement.setNull(4, Types.INTEGER);
            } else {
                statement.setInt(4, record.getHumidity());
            }
            if (record.getWindSpeed() == null) {
                statement.setNull(5, Types.DECIMAL);
            } else {
                statement.setBigDecimal(5, record.getWindSpeed());
            }
            statement.setString(6, record.getWeatherCondition());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    record.setWeatherId(keys.getInt(1));
                }
            }
        }
        return record;
    }

    public Optional<WeatherRecord> findLatestForUser(int userId) throws SQLException {
        String sql = """
                SELECT weather_id, user_id, city, temperature, humidity,
                       wind_speed, weather_condition, fetched_at
                FROM weather_records
                WHERE user_id = ?
                ORDER BY fetched_at DESC, weather_id DESC
                LIMIT 1
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(mapRecord(result));
                }
            }
        }
        return Optional.empty();
    }

    private WeatherRecord mapRecord(ResultSet result) throws SQLException {
        WeatherRecord record = new WeatherRecord();
        record.setWeatherId(result.getInt("weather_id"));
        record.setUserId(result.getInt("user_id"));
        record.setCity(result.getString("city"));
        record.setTemperature(result.getBigDecimal("temperature"));
        int humidity = result.getInt("humidity");
        record.setHumidity(result.wasNull() ? null : humidity);
        record.setWindSpeed(result.getBigDecimal("wind_speed"));
        record.setWeatherCondition(result.getString("weather_condition"));
        Timestamp fetchedAt = result.getTimestamp("fetched_at");
        if (fetchedAt != null) {
            record.setFetchedAt(fetchedAt.toLocalDateTime());
        }
        return record;
    }
}
