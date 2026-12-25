package com.group9.mealwise.services;

import com.group9.mealwise.models.HistoryRow;
import com.group9.mealwise.models.MealLog;
import com.group9.mealwise.models.MealPlanItem;
import com.group9.mealwise.models.User;
import com.group9.mealwise.models.WeatherRecord;
import com.group9.mealwise.models.WeekDayPlan;
import com.group9.mealwise.repositories.MealLogRepository;
import com.group9.mealwise.repositories.WeatherRecordRepository;
import com.group9.mealwise.repositories.WeeklyPlanRepository;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Meal rules for Group 9.
 * Saving writes to meal_logs, and planned meals also go into the weekly plan tables.
 */
public class MealService {

    private final MealLogRepository mealLogRepository = new MealLogRepository();
    private final WeeklyPlanRepository weeklyPlanRepository = new WeeklyPlanRepository();
    private final WeatherRecordRepository weatherRecordRepository = new WeatherRecordRepository();

    public MealLog saveMeal(User user, LocalDate mealDate, String mealType,
                            String mealName, String mealTimeText, String uiStatus,
                            String notes) throws SQLException {
        return saveMeal(user, mealDate, mealType, mealName, mealTimeText, uiStatus, notes, null);
    }

    /**
     * Saves one meal for the signed-in student.
     * imagePath is optional. If the student chose a photo, MealImageStore
     * already copied it and this method stores that path in meal_logs.
     */
    public MealLog saveMeal(User user, LocalDate mealDate, String mealType,
                            String mealName, String mealTimeText, String uiStatus,
                            String notes, String imagePath) throws SQLException {

        MealLog mealLog = new MealLog();
        mealLog.setUserId(user.getUserId());
        mealLog.setWeatherId(latestWeatherId(user)); // Attach the latest weather snapshot, if one exists.
        mealLog.setMealDate(mealDate);
        mealLog.setMealType(mealType);
        mealLog.setMealName(mealName.trim());
        mealLog.setMealTime(parseTime(mealTimeText));
        mealLog.setStatus(toDatabaseStatus(uiStatus));
        mealLog.setNotes(notes == null || notes.isBlank() ? null : notes.trim());
        mealLog.setImagePath(imagePath);

        mealLogRepository.save(mealLog);

        // Planned meals also belong on the weekly planner.
        if ("Planned".equals(mealLog.getStatus())) {
            LocalDate weekStart = weekStart(mealDate);
            int planId = weeklyPlanRepository.findOrCreatePlan(user.getUserId(), weekStart);

            MealPlanItem item = new MealPlanItem();
            item.setPlanId(planId);
            item.setMealDate(mealDate);
            item.setMealType(mealType);
            item.setMealName(mealLog.getMealName());
            item.setNotes(mealLog.getNotes());
            weeklyPlanRepository.savePlanItem(item);
        }

        return mealLog;
    }

    public Optional<MealLog> findMeal(User user, int mealId) throws SQLException {
        return Optional.ofNullable(mealLogRepository.findById(mealId, user.getUserId()));
    }

    /**
     * Updates an existing meal. The original weather_id is kept.
     * Weekly plan slots are moved or cleared when the date, type, or status changes.
     */
    public MealLog updateMeal(User user, int mealId, LocalDate mealDate, String mealType,
                              String mealName, String mealTimeText, String uiStatus,
                              String notes, String imagePath) throws SQLException {
        MealLog existing = mealLogRepository.findById(mealId, user.getUserId());
        if (existing == null) {
            throw new IllegalArgumentException("That meal could not be found.");
        }

        LocalDate oldDate = existing.getMealDate();
        String oldType = existing.getMealType();

        existing.setMealDate(mealDate);
        existing.setMealType(mealType);
        existing.setMealName(mealName.trim());
        existing.setMealTime(parseTime(mealTimeText));
        existing.setStatus(toDatabaseStatus(uiStatus));
        existing.setNotes(notes == null || notes.isBlank() ? null : notes.trim());
        existing.setImagePath(imagePath);
        mealLogRepository.update(existing);

        syncPlanSlot(user, oldDate, oldType);
        if (!oldDate.equals(mealDate) || !oldType.equals(mealType)) {
            syncPlanSlot(user, mealDate, mealType);
        }
        return existing;
    }

    /**
     * Deletes one meal_logs row, then refreshes the matching weekly plan slot.
     */
    public void deleteMeal(User user, int mealId) throws SQLException {
        MealLog existing = mealLogRepository.findById(mealId, user.getUserId());
        if (existing == null) {
            throw new IllegalArgumentException("That meal could not be found.");
        }
        mealLogRepository.delete(mealId, user.getUserId());
        syncPlanSlot(user, existing.getMealDate(), existing.getMealType());
    }

    public List<WeekDayPlan> loadWeek(User user, LocalDate weekStart) throws SQLException {
        LocalDate weekEnd = weekStart.plusDays(6);
        Integer planId = weeklyPlanRepository.findPlanId(user.getUserId(), weekStart);
        List<MealPlanItem> planItems = planId == null
                ? List.of()
                : weeklyPlanRepository.findItemsByPlan(planId);
        List<MealLog> logs = mealLogRepository.findByUserAndDateRange(
                user.getUserId(), weekStart, weekEnd
        );

        Map<String, String> planned = new HashMap<>();
        for (MealPlanItem item : planItems) {
            planned.put(key(item.getMealDate(), item.getMealType()), item.getMealName());
        }

        Map<String, String> logged = new HashMap<>();
        for (MealLog log : logs) {
            logged.putIfAbsent(key(log.getMealDate(), log.getMealType()), log.getMealName());
        }

        List<WeekDayPlan> rows = new ArrayList<>();
        DateTimeFormatter dayName = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH);
        DateTimeFormatter dayDate = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);
        String todayWeather = weatherRecordRepository.findLatestForUser(user.getUserId())
                .map(WeatherRecord::summary)
                .orElse("Not recorded");

        for (int i = 0; i < 7; i++) {
            LocalDate date = weekStart.plusDays(i);
            String dayLabel = dayName.format(date) + "  " + dayDate.format(date);
            if (date.equals(LocalDate.now())) {
                dayLabel += "  Today";
            }

            String weatherLabel = weatherForDate(logs, date);
            if ("Not recorded".equals(weatherLabel) && date.equals(LocalDate.now())) {
                weatherLabel = todayWeather;
            }

            rows.add(new WeekDayPlan(
                    dayLabel,
                    weatherLabel,
                    mealName(planned, logged, date, "Breakfast"),
                    mealName(planned, logged, date, "Lunch"),
                    mealName(planned, logged, date, "Dinner")
            ));
        }

        return rows;
    }

    public List<HistoryRow> loadHistory(User user) throws SQLException {
        List<HistoryRow> rows = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);

        for (MealLog meal : mealLogRepository.findByUser(user.getUserId())) {
            rows.add(new HistoryRow(
                    meal.getMealId(),
                    meal.getMealDate().format(formatter),
                    meal.getMealType(),
                    meal.getMealName(),
                    cleanCity(meal.getCity()),
                    meal.getWeatherSummary(),
                    meal.displayStatus(),
                    meal.hasImage() ? "Yes" : "No"
            ));
        }
        return rows;
    }

    public List<MealLog> loadMealsForDate(User user, LocalDate date) throws SQLException {
        return mealLogRepository.findByUserAndDateRange(user.getUserId(), date, date);
    }

    public int countPlannedThisWeek(User user, LocalDate weekStart) throws SQLException {
        return weeklyPlanRepository.countItemsForWeek(user.getUserId(), weekStart);
    }

    public int countLoggedToday(User user) throws SQLException {
        return mealLogRepository.countByUserDateAndStatus(
                user.getUserId(), LocalDate.now(), "Completed"
        );
    }

    public int countLoggedTotal(User user) throws SQLException {
        return mealLogRepository.countByUserAndStatus(user.getUserId(), "Completed");
    }

    public static LocalDate weekStart(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /**
     * Keeps meal_plan_items in line with the meals still saved for that day and type.
     * A planned meal stays on the weekly table. If nothing planned remains, the slot is cleared
     * so a deleted meal does not stay on the planner.
     */
    private void syncPlanSlot(User user, LocalDate mealDate, String mealType) throws SQLException {
        List<MealLog> remaining = mealLogRepository.findByUserDateAndType(
                user.getUserId(), mealDate, mealType
        );
        MealLog planned = remaining.stream()
                .filter(meal -> "Planned".equals(meal.getStatus()))
                .findFirst()
                .orElse(null);

        if (planned == null) {
            weeklyPlanRepository.deletePlanItem(user.getUserId(), mealDate, mealType);
            return;
        }

        int planId = weeklyPlanRepository.findOrCreatePlan(user.getUserId(), weekStart(mealDate));
        MealPlanItem item = new MealPlanItem();
        item.setPlanId(planId);
        item.setMealDate(mealDate);
        item.setMealType(mealType);
        item.setMealName(planned.getMealName());
        item.setNotes(planned.getNotes());
        weeklyPlanRepository.savePlanItem(item);
    }

    private Integer latestWeatherId(User user) throws SQLException {
        return weatherRecordRepository.findLatestForUser(user.getUserId())
                .map(WeatherRecord::getWeatherId)
                .orElse(null);
    }

    /**
     * The form says Logged, but meal_logs.status only allows Planned, Completed, or Skipped.
     * Logged is stored as Completed.
     */
    private String toDatabaseStatus(String uiStatus) {
        if (uiStatus != null && uiStatus.equalsIgnoreCase("Logged")) {
            return "Completed";
        }
        if (uiStatus != null && uiStatus.equalsIgnoreCase("Skipped")) {
            return "Skipped";
        }
        return "Planned";
    }

    private LocalTime parseTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String text = value.trim().toUpperCase(Locale.ENGLISH);
        List<DateTimeFormatter> formatters = List.of(
                DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH),
                DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH),
                DateTimeFormatter.ofPattern("H:mm", Locale.ENGLISH),
                DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)
        );
        for (DateTimeFormatter formatter : formatters) {
            try {
                return LocalTime.parse(text, formatter);
            } catch (DateTimeParseException ignored) {
                // Try the next accepted time format.
            }
        }
        throw new IllegalArgumentException("Please enter time like 12:30 PM.");
    }

    private String mealName(Map<String, String> planned, Map<String, String> logged,
                            LocalDate date, String mealType) {
        String key = key(date, mealType);
        if (planned.containsKey(key)) {
            return planned.get(key);
        }
        if (logged.containsKey(key)) {
            return logged.get(key);
        }
        return "—";
    }

    private String weatherForDate(List<MealLog> logs, LocalDate date) {
        for (MealLog log : logs) {
            if (date.equals(log.getMealDate())
                    && log.getWeatherSummary() != null
                    && !"Not recorded".equals(log.getWeatherSummary())) {
                return log.getWeatherSummary();
            }
        }
        return "Not recorded";
    }

    private String key(LocalDate date, String mealType) {
        return date + "|" + mealType;
    }

    private String cleanCity(String city) {
        if (city == null || city.isBlank()) {
            return "Accra";
        }
        return city.replace(", Ghana", "").trim();
    }
}
