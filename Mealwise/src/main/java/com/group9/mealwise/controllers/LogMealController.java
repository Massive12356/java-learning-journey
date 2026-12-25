package com.group9.mealwise.controllers;

import com.group9.mealwise.models.MealLog;
import com.group9.mealwise.models.WeatherRecord;
import com.group9.mealwise.services.MealService;
import com.group9.mealwise.utils.MealImageStore;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Optional;

/**
 * Controller for the Log a meal form.
 * Save writes the meal to meal_logs. Planned meals also go to the weekly plan tables.
 */
public class LogMealController extends WorkspaceController {

    private final MealService mealService = new MealService();

    // Breakfast, Lunch, or Dinner. Lunch is selected by default.
    private String selectedMealType = "Lunch";

    // The photo the student picked. Null means the meal is saved without a picture.
    private File selectedPhotoFile;

    // When this is set, Save updates that meal instead of inserting a new one.
    private MealLog editingMeal;

    // Photo already stored for the meal being edited. Kept if no new photo is chosen.
    private String existingImagePath;

    @FXML
    private DatePicker mealDatePicker;

    @FXML
    private TextField cityField;

    @FXML
    private ToggleButton breakfastTypeButton;

    @FXML
    private ToggleButton lunchTypeButton;

    @FXML
    private ToggleButton dinnerTypeButton;

    @FXML
    private TextField mealNameField;

    @FXML
    private TextField mealTimeField;

    @FXML
    private ComboBox<String> statusComboBox;

    @FXML
    private TextArea notesArea;

    @FXML
    private Label formMessageLabel;

    @FXML
    private ImageView weatherImageView;

    @FXML
    private StackPane weatherNoteImagePane;

    @FXML
    private Label weatherNoteTitleLabel;

    @FXML
    private Label weatherNoteCopyLabel;

    @FXML
    private Label ideaOneTitleLabel;

    @FXML
    private Label ideaOneSubtitleLabel;

    @FXML
    private Label ideaTwoTitleLabel;

    @FXML
    private Label ideaTwoSubtitleLabel;

    @FXML
    private Label photoFileLabel;

    @FXML
    private ImageView mealPhotoPreview;

    @FXML
    private Button saveMealButton;

    @FXML
    private Button cancelMealButton;

    @FXML
    private Button choosePhotoButton;

    @FXML
    private Label saveMealIcon;

    @FXML
    private ProgressIndicator saveProgress;

    @FXML
    private ProgressIndicator weatherProgress;

    @FXML
    private Label weatherSunIcon;

    @FXML
    private Label logMealHeadingLabel;

    @FXML
    private Label logMealDescriptionLabel;

    @FXML
    private Button backButton;

    @FXML
    public void initialize() {
        // Show dates as "25 December 2026" instead of the default short format.
        if (mealDatePicker != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);
            mealDatePicker.setConverter(new StringConverter<>() {
                @Override
                public String toString(LocalDate date) {
                    return date == null ? "" : formatter.format(date);
                }

                @Override
                public LocalDate fromString(String value) {
                    if (value == null || value.isBlank()) {
                        return null;
                    }
                    try {
                        return LocalDate.parse(value, formatter);
                    } catch (DateTimeParseException exception) {
                        return mealDatePicker.getValue();
                    }
                }
            });
            mealDatePicker.setValue(LocalDate.now());
        }
        if (statusComboBox != null) {
            statusComboBox.getItems().setAll("Planned", "Logged");
            statusComboBox.setValue("Planned");
        }
        if (weatherImageView != null) {
            weatherImageView.setPreserveRatio(true);
            weatherImageView.setSmooth(true);
        }
        selectMealType("Lunch");
        hideMessage();
        setSaving(false);
        setWeatherLoading(true);
        if (mealPhotoPreview != null) {
            mealPhotoPreview.setPreserveRatio(true);
            mealPhotoPreview.setSmooth(true);
        }
    }

    /**
     * Opens the Windows file picker so the student can attach a meal photo.
     * The picture is only previewed here. It is copied to disk when Save is clicked.
     */
    @FXML
    private void chooseMealPhoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose a meal photo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        Stage stage = (Stage) mealNameField.getScene().getWindow();
        File file = chooser.showOpenDialog(stage);
        if (file == null) {
            return; // The student closed the picker without choosing a file.
        }
        if (!MealImageStore.isSupportedImage(file)) {
            showMessage("Please choose a PNG, JPG, JPEG, or GIF photo.", false);
            return;
        }

        selectedPhotoFile = file;
        photoFileLabel.setText(file.getName());
        mealPhotoPreview.setImage(new Image(file.toURI().toString()));
        mealPhotoPreview.setVisible(true);
        mealPhotoPreview.setManaged(true);
    }

    /**
     * Called before setUser when Meal history opens this form for editing.
     */
    public void startEdit(MealLog meal) {
        this.editingMeal = meal;
        this.existingImagePath = meal == null ? null : meal.getImagePath();
    }

    @Override
    protected void onUserReady() {
        if (cityField != null) {
            cityField.setText(cityName() + ", Ghana");
        }
        if (editingMeal != null) {
            fillEditForm(editingMeal);
        }
        latestSavedWeather().ifPresent(this::applyWeather);
        fetchLiveWeather();
    }

    private void fillEditForm(MealLog meal) {
        if (logMealHeadingLabel != null) {
            logMealHeadingLabel.setText("Edit meal.");
        }
        if (logMealDescriptionLabel != null) {
            logMealDescriptionLabel.setText("Change the saved meal, then click Save changes.");
        }
        if (backButton != null) {
            backButton.setText("Back to history");
        }
        if (saveMealButton != null) {
            saveMealButton.setText("Save changes");
        }
        if (mealDatePicker != null) {
            mealDatePicker.setValue(meal.getMealDate());
        }
        selectMealType(meal.getMealType());
        if (mealNameField != null) {
            mealNameField.setText(meal.getMealName());
        }
        if (mealTimeField != null && meal.getMealTime() != null) {
            mealTimeField.setText(meal.getMealTime().format(
                    DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)
            ));
        }
        if (statusComboBox != null) {
            if ("Skipped".equals(meal.getStatus()) && !statusComboBox.getItems().contains("Skipped")) {
                statusComboBox.getItems().add("Skipped");
            }
            statusComboBox.setValue(meal.displayStatus());
        }
        if (notesArea != null) {
            notesArea.setText(meal.getNotes() == null ? "" : meal.getNotes());
        }
        showExistingPhoto(meal.getImagePath());
    }

    private void showExistingPhoto(String imagePath) {
        if (imagePath == null || imagePath.isBlank()) {
            return;
        }
        File file = new File(imagePath);
        if (!file.isFile() || mealPhotoPreview == null) {
            return;
        }
        photoFileLabel.setText(file.getName());
        mealPhotoPreview.setImage(new Image(file.toURI().toString()));
        mealPhotoPreview.setVisible(true);
        mealPhotoPreview.setManaged(true);
    }

    @Override
    protected void onRefresh() {
        fetchLiveWeather();
    }

    private void fetchLiveWeather() {
        setWeatherLoading(true);
        if (refreshButton != null) {
            refreshButton.setDisable(true);
        }
        if (weatherNoteTitleLabel != null) {
            weatherNoteTitleLabel.setText("Loading weather...");
            weatherNoteCopyLabel.setText("Fetching live weather for your city.");
        }

        Task<WeatherRecord> task = new Task<>() {
            @Override
            protected WeatherRecord call() throws Exception {
                return weatherService.refreshWeather(currentUser);
            }
        };
        task.setOnSucceeded(event -> {
            applyWeather(task.getValue());
            setWeatherLoading(false);
            if (refreshButton != null) {
                refreshButton.setDisable(false);
            }
        });
        task.setOnFailed(event -> {
            task.getException().printStackTrace();
            Optional<WeatherRecord> saved = latestSavedWeather();
            if (saved.isPresent()) {
                applyWeather(saved.get());
            } else if (weatherNoteTitleLabel != null) {
                weatherNoteTitleLabel.setText("Weather unavailable");
                weatherNoteCopyLabel.setText("Could not load live weather. You can still save a meal.");
            }
            setWeatherLoading(false);
            if (refreshButton != null) {
                refreshButton.setDisable(false);
            }
        });

        Thread thread = new Thread(task, "mealwise-weather");
        thread.setDaemon(true);
        thread.start();
    }

    private void applyWeather(WeatherRecord weather) {
        weatherNoteTitleLabel.setText(weather.summary() + " · " + weather.getCity());
        weatherNoteCopyLabel.setText(weatherService.suggestionDescription(weather));
        if (weatherNoteImagePane != null) {
            weatherNoteImagePane.setVisible(true);
            weatherNoteImagePane.setManaged(true);
        }

        // Show the weather rule only. Do not fill sample meal names.
        if (weatherService.isHot(weather)) {
            ideaOneTitleLabel.setText("Choose a light meal");
            ideaOneSubtitleLabel.setText("Warm weather: a light breakfast, lunch, or dinner is the better fit.");
        } else {
            ideaOneTitleLabel.setText("Choose a warm meal");
            ideaOneSubtitleLabel.setText("Cool weather: porridge, soup, or stew is the better fit.");
        }
        ideaTwoTitleLabel.setText("");
        ideaTwoSubtitleLabel.setText("");
    }

    @FXML
    private void selectBreakfast() {
        selectMealType("Breakfast");
    }

    @FXML
    private void selectLunch() {
        selectMealType("Lunch");
    }

    @FXML
    private void selectDinner() {
        selectMealType("Dinner");
    }

    @FXML
    private void handleSaveMeal() {
        String mealName = mealNameField.getText() == null ? "" : mealNameField.getText().trim();
        if (mealDatePicker.getValue() == null) {
            showMessage("Please choose a meal date.", false);
            return;
        }
        if (mealName.isEmpty()) {
            showMessage("Please enter a meal name.", false);
            mealNameField.requestFocus();
            return;
        }
        if (currentUser == null) {
            showMessage("Please sign in before saving a meal.", false);
            return;
        }

        // Copy the values first. The form is cleared only after MySQL accepts the meal.
        LocalDate mealDate = mealDatePicker.getValue();
        String mealType = selectedMealType;
        String mealTime = mealTimeField.getText();
        String status = statusComboBox.getValue();
        String notes = notesArea.getText();
        File photoFile = selectedPhotoFile;

        setSaving(true);
        showMessage("Saving meal...", true);

        Task<Void> saveTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                // Copy the photo first, then store the new file path with the meal row.
                String imagePath = null;
                if (photoFile != null) {
                    imagePath = MealImageStore.saveCopy(photoFile);
                }
                if (editingMeal == null) {
                    mealService.saveMeal(
                            currentUser,
                            mealDate,
                            mealType,
                            mealName,
                            mealTime,
                            status,
                            notes,
                            imagePath
                    );
                } else {
                    // Keep the old photo unless the student chose a new file.
                    String pathToSave = imagePath != null ? imagePath : existingImagePath;
                    mealService.updateMeal(
                            currentUser,
                            editingMeal.getMealId(),
                            mealDate,
                            mealType,
                            mealName,
                            mealTime,
                            status,
                            notes,
                            pathToSave
                    );
                }
                return null;
            }
        };

        saveTask.setOnSucceeded(event -> {
            setSaving(false);
            if (editingMeal != null) {
                openMealHistory();
                return;
            }
            clearForm();
            showMessage(mealType + " saved to MySQL: " + mealName + ".", true);
        });
        saveTask.setOnFailed(event -> {
            setSaving(false);
            Throwable error = saveTask.getException();
            if (error != null) {
                error.printStackTrace();
            }
            if (error instanceof IllegalArgumentException) {
                showMessage(error.getMessage(), false);
            } else if (error instanceof IOException) {
                showMessage("The meal photo could not be saved.", false);
            } else {
                showMessage("The meal could not be saved. Check the database connection.", false);
            }
        });

        Thread thread = new Thread(saveTask, "mealwise-save-meal");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Loading state for Save meal.
     * The button shows a spinner and the form is locked until MySQL finishes.
     */
    private void setSaving(boolean saving) {
        if (saveMealButton != null) {
            saveMealButton.setDisable(saving);
            String idleText = editingMeal == null ? "Save meal" : "Save changes";
            saveMealButton.setText(saving ? "Saving..." : idleText);
        }
        if (saveMealIcon != null) {
            saveMealIcon.setVisible(!saving);
            saveMealIcon.setManaged(!saving);
        }
        if (saveProgress != null) {
            saveProgress.setVisible(saving);
            saveProgress.setManaged(saving);
        }
        if (cancelMealButton != null) {
            cancelMealButton.setDisable(saving);
        }
        if (choosePhotoButton != null) {
            choosePhotoButton.setDisable(saving);
        }
        if (mealNameField != null) {
            mealNameField.setDisable(saving);
        }
        if (mealTimeField != null) {
            mealTimeField.setDisable(saving);
        }
        if (notesArea != null) {
            notesArea.setDisable(saving);
        }
        if (statusComboBox != null) {
            statusComboBox.setDisable(saving);
        }
        if (mealDatePicker != null) {
            mealDatePicker.setDisable(saving);
        }
    }

    private void setWeatherLoading(boolean loading) {
        if (weatherProgress != null) {
            weatherProgress.setVisible(loading);
            weatherProgress.setManaged(loading);
        }
        if (weatherSunIcon != null) {
            weatherSunIcon.setVisible(!loading);
            weatherSunIcon.setManaged(!loading);
        }
    }

    /**
     * After a successful save, reset the form so the next meal can be entered.
     * City stays filled because it comes from the signed-in student.
     */
    private void clearForm() {
        if (mealDatePicker != null) {
            mealDatePicker.setValue(LocalDate.now());
        }
        if (mealNameField != null) {
            mealNameField.clear();
        }
        if (notesArea != null) {
            notesArea.clear();
        }
        if (statusComboBox != null) {
            statusComboBox.setValue("Planned");
        }
        selectMealType("Lunch");
        clearPhotoSelection();
        if (mealNameField != null) {
            mealNameField.requestFocus();
        }
    }

    private void clearPhotoSelection() {
        selectedPhotoFile = null;
        if (photoFileLabel != null) {
            photoFileLabel.setText("No photo selected");
        }
        if (mealPhotoPreview != null) {
            mealPhotoPreview.setImage(null);
            mealPhotoPreview.setVisible(false);
            mealPhotoPreview.setManaged(false);
        }
    }

    @FXML
    private void handleCancel() {
        if (editingMeal != null) {
            openMealHistory();
            return;
        }
        openWeeklyPlanner();
    }

    private void selectMealType(String mealType) {
        selectedMealType = mealType;
        setTypeState(breakfastTypeButton, "Breakfast".equals(mealType));
        setTypeState(lunchTypeButton, "Lunch".equals(mealType));
        setTypeState(dinnerTypeButton, "Dinner".equals(mealType));

        if (mealTimeField != null) {
            switch (mealType) {
                case "Breakfast" -> mealTimeField.setText("7:30 AM");
                case "Dinner" -> mealTimeField.setText("6:30 PM");
                default -> mealTimeField.setText("12:30 PM");
            }
        }
    }

    private void setTypeState(ToggleButton button, boolean selected) {
        if (button == null) {
            return;
        }
        button.setSelected(selected);
        button.getStyleClass().remove("selected");
        if (selected) {
            button.getStyleClass().add("selected");
        }
    }

    private void showMessage(String message, boolean success) {
        if (formMessageLabel == null) {
            return;
        }
        formMessageLabel.setText(message);
        formMessageLabel.getStyleClass().removeAll("form-message-error", "form-message-success");
        formMessageLabel.getStyleClass().add(success ? "form-message-success" : "form-message-error");
        formMessageLabel.setVisible(true);
        formMessageLabel.setManaged(true);
    }

    private void hideMessage() {
        if (formMessageLabel == null) {
            return;
        }
        formMessageLabel.setText("");
        formMessageLabel.setVisible(false);
        formMessageLabel.setManaged(false);
    }
}
