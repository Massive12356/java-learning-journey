package com.group9.mealwise;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import com.group9.mealwise.utils.DatabaseConfig;
import com.group9.mealwise.repositories.DatabaseTest;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        DatabaseConfig.testConnection();
        DatabaseTest.testDatabase();

        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/group9/mealwise/fxml/hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("Mealwise");
        stage.setScene(scene);
        stage.show();
    }
}
