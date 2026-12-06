module com.grading {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;

    opens com.grading to javafx.fxml;
    exports com.grading;
}
