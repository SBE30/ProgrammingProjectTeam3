module com.grading {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;
    requires jbcrypt;

    opens com.grading to javafx.fxml;
    exports com.grading;
}
