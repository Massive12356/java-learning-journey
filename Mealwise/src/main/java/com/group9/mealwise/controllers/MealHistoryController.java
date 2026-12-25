package com.group9.mealwise.controllers;

import com.group9.mealwise.models.HistoryRow;
import com.group9.mealwise.models.MealLog;
import com.group9.mealwise.services.MealService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Loads meal_logs for the signed-in student into a TableView.
 * Search and the meal-type filter only hide rows on screen.
 * Edit and Remove change the selected meal in MySQL.
 */
public class MealHistoryController extends WorkspaceController {

    private final MealService mealService = new MealService();
    private List<HistoryRow> allRows = List.of();

    @FXML
    private Label historyRangeLabel;

    @FXML
    private Label historyFooterLabel;

    @FXML
    private ComboBox<String> mealTypeFilter;

    @FXML
    private TextField searchField;

    @FXML
    private TableView<HistoryRow> historyTable;

    @FXML
    private TableColumn<HistoryRow, String> dateColumn;

    @FXML
    private TableColumn<HistoryRow, String> typeColumn;

    @FXML
    private TableColumn<HistoryRow, String> mealColumn;

    @FXML
    private TableColumn<HistoryRow, String> cityColumn;

    @FXML
    private TableColumn<HistoryRow, String> weatherColumn;

    @FXML
    private TableColumn<HistoryRow, String> statusColumn;

    @FXML
    private TableColumn<HistoryRow, String> photoColumn;

    @FXML
    private Button editMealButton;

    @FXML
    private Button removeMealButton;

    @FXML
    public void initialize() {
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("dateLabel"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("mealType"));
        mealColumn.setCellValueFactory(new PropertyValueFactory<>("mealName"));
        cityColumn.setCellValueFactory(new PropertyValueFactory<>("city"));
        weatherColumn.setCellValueFactory(new PropertyValueFactory<>("weatherLabel"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("statusLabel"));
        photoColumn.setCellValueFactory(new PropertyValueFactory<>("photoLabel"));
        historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        if (mealTypeFilter != null) {
            mealTypeFilter.getItems().setAll("All meal types", "Breakfast", "Lunch", "Dinner");
            mealTypeFilter.setValue("All meal types");
        }

        historyTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldRow, newRow) -> setActionButtonsEnabled(newRow != null)
        );
        // Double-click a row to open the same edit form as the Edit button.
        historyTable.setRowFactory(table -> {
            TableRow<HistoryRow> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    editSelectedMeal();
                }
            });
            return row;
        });
        setActionButtonsEnabled(false);
    }

    @Override
    protected void onUserReady() {
        loadHistory();
    }

    @Override
    protected void onRefresh() {
        loadHistory();
    }

    @FXML
    private void searchRecords() {
        applyFilters();
    }

    @FXML
    private void editSelectedMeal() {
        HistoryRow selected = historyTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            historyFooterLabel.setText("Select a meal first");
            return;
        }
        try {
            Optional<MealLog> meal = mealService.findMeal(currentUser, selected.getMealId());
            if (meal.isEmpty()) {
                historyFooterLabel.setText("That meal is no longer in MySQL");
                loadHistory();
                return;
            }
            openEditMeal(meal.get());
        } catch (SQLException exception) {
            exception.printStackTrace();
            historyFooterLabel.setText("Could not open that meal");
        }
    }

    @FXML
    private void removeSelectedMeal() {
        HistoryRow selected = historyTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            historyFooterLabel.setText("Select a meal first");
            return;
        }
        if (!confirmRemove(selected)) {
            return;
        }
        try {
            mealService.deleteMeal(currentUser, selected.getMealId());
            loadHistory();
            historyFooterLabel.setText("Removed " + selected.getMealName());
        } catch (SQLException | IllegalArgumentException exception) {
            exception.printStackTrace();
            historyFooterLabel.setText("Could not remove that meal");
        }
    }

    private void loadHistory() {
        try {
            allRows = mealService.loadHistory(currentUser);
            historyRangeLabel.setText(allRows.isEmpty() ? "No records yet" : allRows.size() + " saved records");
            applyFilters();
        } catch (SQLException exception) {
            exception.printStackTrace();
            historyTable.setItems(FXCollections.observableArrayList());
            historyFooterLabel.setText("Could not load meal records");
        }
    }

    private void applyFilters() {
        String type = mealTypeFilter == null ? "All meal types" : mealTypeFilter.getValue();
        String query = searchField == null || searchField.getText() == null
                ? ""
                : searchField.getText().trim().toLowerCase();

        List<HistoryRow> filtered = allRows.stream()
                .filter(row -> type == null || "All meal types".equals(type) || type.equals(row.getMealType()))
                .filter(row -> query.isEmpty() || row.getMealName().toLowerCase().contains(query))
                .toList();

        historyTable.setItems(FXCollections.observableArrayList(filtered));
        historyFooterLabel.setText(filtered.size() + " meal records");
        setActionButtonsEnabled(false);
    }

    private void setActionButtonsEnabled(boolean enabled) {
        if (editMealButton != null) {
            editMealButton.setDisable(!enabled);
        }
        if (removeMealButton != null) {
            removeMealButton.setDisable(!enabled);
        }
    }

    private boolean confirmRemove(HistoryRow row) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(historyTable.getScene().getWindow());
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Remove meal");
        dialog.setHeaderText(null);

        Label title = new Label("Remove this meal?");
        title.getStyleClass().add("dialog-title");

        Label message = new Label(row.getMealName() + " will be deleted from meal history and the weekly plan.");
        message.setWrapText(true);
        message.getStyleClass().add("dialog-copy");

        VBox content = new VBox(10, title, message);
        content.setPadding(new Insets(8, 4, 4, 4));
        dialog.getDialogPane().setContent(content);

        ButtonType keepButton = new ButtonType("Keep meal", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType removeButton = new ButtonType("Remove", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(keepButton, removeButton);
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/group9/mealwise/css/dashboard.css").toExternalForm()
        );
        dialog.getDialogPane().getStyleClass().add("sign-out-dialog");

        Optional<ButtonType> result = dialog.showAndWait();
        return result.isPresent() && result.get() == removeButton;
    }
}
