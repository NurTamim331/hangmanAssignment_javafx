module com.example.logoutpractice {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.logoutpractice to javafx.fxml;
    exports com.example.logoutpractice;
}