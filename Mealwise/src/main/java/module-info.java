module com.group9.mealwise {

    // JavaFX
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    // Database connectivity
    requires java.sql;

    // JSON processing. Gson will also parse the weather API response.
    requires com.google.gson;

    // WeatherService calls Open-Meteo over HTTP.
    requires java.net.http;

    // Allow JavaFX to access application classes
    opens com.group9.mealwise to javafx.fxml;

    opens com.group9.mealwise.controllers to javafx.fxml;
    opens com.group9.mealwise.models to javafx.base;

    // Export the main application package
    exports com.group9.mealwise;
}
