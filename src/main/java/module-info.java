module com.grading {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.grading to javafx.fxml;
    exports com.grading;
}
