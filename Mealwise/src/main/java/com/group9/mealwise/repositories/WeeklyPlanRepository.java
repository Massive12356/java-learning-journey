package com.group9.mealwise.repositories;

import com.group9.mealwise.models.MealPlanItem;
import com.group9.mealwise.utils.DatabaseConfig;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC access for weekly_plans and meal_plan_items.
 */
public class WeeklyPlanRepository {

    public int findOrCreatePlan(int userId, LocalDate weekStart) throws SQLException {
        Integer existing = findPlanId(userId, weekStart);
        if (existing != null) {
            return existing;
        }

        String sql = "INSERT INTO weekly_plans (user_id, week_start) VALUES (?, ?)";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, userId);
            statement.setDate(2, Date.valueOf(weekStart));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Weekly plan could not be created.");
    }

    public Integer findPlanId(int userId, LocalDate weekStart) throws SQLException {
        String sql = "SELECT plan_id FROM weekly_plans WHERE user_id = ? AND week_start = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setDate(2, Date.valueOf(weekStart));
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt("plan_id") : null;
            }
        }
    }

    public void savePlanItem(MealPlanItem item) throws SQLException {
        // If the same day and meal type already exists, update the meal name.
        String sql = """
                INSERT INTO meal_plan_items (plan_id, meal_date, meal_type, meal_name, notes)
                VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    meal_name = VALUES(meal_name),
                    notes = VALUES(notes)
                """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, item.getPlanId());
            statement.setDate(2, Date.valueOf(item.getMealDate()));
            statement.setString(3, item.getMealType());
            statement.setString(4, item.getMealName());
            statement.setString(5, item.getNotes());
            statement.executeUpdate();
        }
    }

    public List<MealPlanItem> findItemsByPlan(int planId) throws SQLException {
        String sql = """
                SELECT item_id, plan_id, meal_date, meal_type, meal_name, notes
                FROM meal_plan_items
                WHERE plan_id = ?
                ORDER BY meal_date, meal_type
                """;

        List<MealPlanItem> items = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, planId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    MealPlanItem item = new MealPlanItem();
                    item.setItemId(result.getInt("item_id"));
                    item.setPlanId(result.getInt("plan_id"));
                    item.setMealDate(result.getDate("meal_date").toLocalDate());
                    item.setMealType(result.getString("meal_type"));
                    item.setMealName(result.getString("meal_name"));
                    item.setNotes(result.getString("notes"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    /**
     * Removes one breakfast, lunch, or dinner slot from this student's weekly plan.
     */
    public void deletePlanItem(int userId, LocalDate mealDate, String mealType) throws SQLException {
        String sql = """
                DELETE i FROM meal_plan_items i
                JOIN weekly_plans p ON p.plan_id = i.plan_id
                WHERE p.user_id = ? AND i.meal_date = ? AND i.meal_type = ?
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setDate(2, Date.valueOf(mealDate));
            statement.setString(3, mealType);
            statement.executeUpdate();
        }
    }

    public int countItemsForWeek(int userId, LocalDate weekStart) throws SQLException {
        String sql = """
                SELECT COUNT(*)
                FROM meal_plan_items i
                JOIN weekly_plans p ON p.plan_id = i.plan_id
                WHERE p.user_id = ? AND p.week_start = ?
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setDate(2, Date.valueOf(weekStart));
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : 0;
            }
        }
    }
}
