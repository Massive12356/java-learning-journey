module com.group9.project1 {
    requires javafx.controls;
    requires javafx.graphics;
    requires javafx.fxml;
    requires java.desktop;
    requires java.sql;
    requires mysql.connector.j;



    opens com.group9.project1 to javafx.fxml;
    exports com.group9.project1;
}