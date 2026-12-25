package com.group9.mealwise.repositories;

import com.group9.mealwise.models.MealSuggestion;
import com.group9.mealwise.utils.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC access for meal_suggestions.
 * Used after weather is fetched and meal ideas are generated.
 */
public class MealSuggestionRepository {

    public MealSuggestion save(MealSuggestion suggestion) throws SQLException {
        String sql = """
                INSERT INTO meal_suggestions
                    (user_id, weather_id, meal_type, meal_name, reason)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, suggestion.getUserId());
            statement.setInt(2, suggestion.getWeatherId());
            statement.setString(3, suggestion.getMealType());
            statement.setString(4, suggestion.getMealName());
            statement.setString(5, suggestion.getReason());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    suggestion.setSuggestionId(keys.getInt(1));
                }
            }
        }
        return suggestion;
    }

    public List<MealSuggestion> findForWeather(int weatherId) throws SQLException {
        String sql = """
                SELECT suggestion_id, user_id, weather_id, meal_type, meal_name, reason
                FROM meal_suggestions
                WHERE weather_id = ?
                ORDER BY suggestion_id
                """;

        List<MealSuggestion> suggestions = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, weatherId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    suggestions.add(mapSuggestion(result));
                }
            }
        }
        return suggestions;
    }

    public List<MealSuggestion> findLatestForUser(int userId) throws SQLException {
        String sql = """
                SELECT suggestion_id, user_id, weather_id, meal_type, meal_name, reason
                FROM meal_suggestions
                WHERE user_id = ?
                ORDER BY created_at DESC, suggestion_id DESC
                LIMIT 3
                """;

        List<MealSuggestion> suggestions = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    suggestions.add(mapSuggestion(result));
                }
            }
        }
        return suggestions;
    }

    private MealSuggestion mapSuggestion(ResultSet result) throws SQLException {
        MealSuggestion suggestion = new MealSuggestion();
        suggestion.setSuggestionId(result.getInt("suggestion_id"));
        suggestion.setUserId(result.getInt("user_id"));
        suggestion.setWeatherId(result.getInt("weather_id"));
        suggestion.setMealType(result.getString("meal_type"));
        suggestion.setMealName(result.getString("meal_name"));
        suggestion.setReason(result.getString("reason"));
        return suggestion;
    }
}
