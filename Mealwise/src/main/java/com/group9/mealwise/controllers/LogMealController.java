package com.group9.mealwise.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.ImageView;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class LogMealController extends WorkspaceController {

    private String selectedMealType = "Lunch";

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
    public void initialize() {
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
    }

    @Override
    protected void onUserReady() {
        if (cityField != null) {
            cityField.setText(cityName() + ", Ghana");
        }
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

        showMessage(
                selectedMealType + " saved: " + mealName + ".",
                true
        );
    }

    @FXML
    private void handleCancel() {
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
