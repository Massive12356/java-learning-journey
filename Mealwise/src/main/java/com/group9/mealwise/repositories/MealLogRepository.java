package com.group9.mealwise.repositories;

import com.group9.mealwise.models.MealLog;
import com.group9.mealwise.utils.DatabaseConfig;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC access for meal_logs.
 * History and dashboard cards read from this table.
 */
public class MealLogRepository {

    public MealLog save(MealLog mealLog) throws SQLException {
        String sql = """
                INSERT INTO meal_logs
                    (user_id, weather_id, meal_date, meal_type, meal_name, meal_time, status, notes, image_path)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, mealLog.getUserId());
            if (mealLog.getWeatherId() == null) {
                statement.setNull(2, Types.INTEGER);
            } else {
                statement.setInt(2, mealLog.getWeatherId());
            }
            statement.setDate(3, Date.valueOf(mealLog.getMealDate()));
            statement.setString(4, mealLog.getMealType());
            statement.setString(5, mealLog.getMealName());
            if (mealLog.getMealTime() == null) {
                statement.setNull(6, Types.TIME);
            } else {
                statement.setTime(6, Time.valueOf(mealLog.getMealTime()));
            }
            statement.setString(7, mealLog.getStatus());
            statement.setString(8, mealLog.getNotes());
            statement.setString(9, mealLog.getImagePath());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    mealLog.setMealId(keys.getInt(1));
                }
            }
        }

        return mealLog;
    }

    /**
     * Loads one meal that belongs to this student.
     * The user_id check stops one student from opening another student's meal.
     */
    public MealLog findById(int mealId, int userId) throws SQLException {
        String sql = """
                SELECT m.meal_id, m.user_id, m.weather_id, m.meal_date, m.meal_type,
                       m.meal_name, m.meal_time, m.status, m.notes, m.image_path, m.created_at,
                       u.city,
                       w.temperature, w.weather_condition, w.city AS weather_city
                FROM meal_logs m
                JOIN users u ON u.user_id = m.user_id
                LEFT JOIN weather_records w ON w.weather_id = m.weather_id
                WHERE m.meal_id = ? AND m.user_id = ?
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, mealId);
            statement.setInt(2, userId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapMeal(result) : null;
            }
        }
    }

    public void update(MealLog mealLog) throws SQLException {
        String sql = """
                UPDATE meal_logs
                SET meal_date = ?, meal_type = ?, meal_name = ?, meal_time = ?,
                    status = ?, notes = ?, image_path = ?
                WHERE meal_id = ? AND user_id = ?
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(mealLog.getMealDate()));
            statement.setString(2, mealLog.getMealType());
            statement.setString(3, mealLog.getMealName());
            if (mealLog.getMealTime() == null) {
                statement.setNull(4, Types.TIME);
            } else {
                statement.setTime(4, Time.valueOf(mealLog.getMealTime()));
            }
            statement.setString(5, mealLog.getStatus());
            statement.setString(6, mealLog.getNotes());
            statement.setString(7, mealLog.getImagePath());
            statement.setInt(8, mealLog.getMealId());
            statement.setInt(9, mealLog.getUserId());
            statement.executeUpdate();
        }
    }

    public void delete(int mealId, int userId) throws SQLException {
        String sql = "DELETE FROM meal_logs WHERE meal_id = ? AND user_id = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, mealId);
            statement.setInt(2, userId);
            statement.executeUpdate();
        }
    }

    public List<MealLog> findByUserDateAndType(int userId, LocalDate date, String mealType)
            throws SQLException {
        String sql = """
                SELECT m.meal_id, m.user_id, m.weather_id, m.meal_date, m.meal_type,
                       m.meal_name, m.meal_time, m.status, m.notes, m.image_path, m.created_at,
                       u.city,
                       w.temperature, w.weather_condition, w.city AS weather_city
                FROM meal_logs m
                JOIN users u ON u.user_id = m.user_id
                LEFT JOIN weather_records w ON w.weather_id = m.weather_id
                WHERE m.user_id = ? AND m.meal_date = ? AND m.meal_type = ?
                ORDER BY m.meal_id DESC
                """;

        List<MealLog> meals = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setDate(2, Date.valueOf(date));
            statement.setString(3, mealType);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    meals.add(mapMeal(result));
                }
            }
        }
        return meals;
    }

    public List<MealLog> findByUser(int userId) throws SQLException {
        String sql = """
                SELECT m.meal_id, m.user_id, m.weather_id, m.meal_date, m.meal_type,
                       m.meal_name, m.meal_time, m.status, m.notes, m.image_path, m.created_at,
                       u.city,
                       w.temperature, w.weather_condition, w.city AS weather_city
                FROM meal_logs m
                JOIN users u ON u.user_id = m.user_id
                LEFT JOIN weather_records w ON w.weather_id = m.weather_id
                WHERE m.user_id = ?
                ORDER BY m.meal_date DESC, m.meal_time DESC, m.meal_id DESC
                """;

        return queryMeals(sql, userId, null, null);
    }

    public List<MealLog> findByUserAndDateRange(int userId, LocalDate start, LocalDate end)
            throws SQLException {
        String sql = """
                SELECT m.meal_id, m.user_id, m.weather_id, m.meal_date, m.meal_type,
                       m.meal_name, m.meal_time, m.status, m.notes, m.image_path, m.created_at,
                       u.city,
                       w.temperature, w.weather_condition, w.city AS weather_city
                FROM meal_logs m
                JOIN users u ON u.user_id = m.user_id
                LEFT JOIN weather_records w ON w.weather_id = m.weather_id
                WHERE m.user_id = ?
                  AND m.meal_date BETWEEN ? AND ?
                ORDER BY m.meal_date, m.meal_type
                """;

        return queryMeals(sql, userId, start, end);
    }

    public int countByUserAndStatus(int userId, String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM meal_logs WHERE user_id = ? AND status = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, status);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : 0;
            }
        }
    }

    public int countByUserDateAndStatus(int userId, LocalDate date, String status)
            throws SQLException {
        String sql = """
                SELECT COUNT(*) FROM meal_logs
                WHERE user_id = ? AND meal_date = ? AND status = ?
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setDate(2, Date.valueOf(date));
            statement.setString(3, status);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : 0;
            }
        }
    }

    private List<MealLog> queryMeals(String sql, int userId, LocalDate start, LocalDate end)
            throws SQLException {
        List<MealLog> meals = new ArrayList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            if (start != null && end != null) {
                statement.setDate(2, Date.valueOf(start));
                statement.setDate(3, Date.valueOf(end));
            }

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    meals.add(mapMeal(result));
                }
            }
        }

        return meals;
    }

    private MealLog mapMeal(ResultSet result) throws SQLException {
        MealLog meal = new MealLog();
        meal.setMealId(result.getInt("meal_id"));
        meal.setUserId(result.getInt("user_id"));
        int weatherId = result.getInt("weather_id");
        meal.setWeatherId(result.wasNull() ? null : weatherId);
        meal.setMealDate(result.getDate("meal_date").toLocalDate());
        meal.setMealType(result.getString("meal_type"));
        meal.setMealName(result.getString("meal_name"));
        Time mealTime = result.getTime("meal_time");
        meal.setMealTime(mealTime == null ? null : mealTime.toLocalTime());
        meal.setStatus(result.getString("status"));
        meal.setNotes(result.getString("notes"));
        meal.setImagePath(result.getString("image_path"));

        String weatherCity = result.getString("weather_city");
        meal.setCity(weatherCity != null ? weatherCity : result.getString("city"));

        if (result.getBigDecimal("temperature") != null) {
            String condition = result.getString("weather_condition");
            meal.setWeatherSummary(
                    result.getBigDecimal("temperature").stripTrailingZeros().toPlainString()
                            + "°C"
                            + (condition == null ? "" : " " + condition)
            );
        } else {
            meal.setWeatherSummary("Not recorded");
        }

        Timestamp createdAt = result.getTimestamp("created_at");
        if (createdAt != null) {
            meal.setCreatedAt(createdAt.toLocalDateTime());
        }
        return meal;
    }
}
