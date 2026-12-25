
module com.group9.mealwise {

    // JavaFX
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    // Database connectivity
    requires java.sql;

    // JSON processing
    requires com.google.gson;

    // Allow JavaFX to access application classes
    opens com.group9.mealwise to javafx.fxml;

    opens com.group9.mealwise.controllers to javafx.fxml;

    // Export the main application package
    exports com.group9.mealwise;
}
