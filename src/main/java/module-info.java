module com.grading {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;
    requires jbcrypt;

    opens com.grading to javafx.fxml;
    opens com.grading.ui to javafx.fxml;
    opens com.grading.ui.viewcontroller to javafx.fxml;
    opens com.grading.ui.viewcontroller.admin to javafx.fxml;
    opens com.grading.ui.viewcontroller.instructor to javafx.fxml;
    opens com.grading.ui.viewcontroller.student to javafx.fxml;
    opens com.grading.ui.viewcontroller.report to javafx.fxml;
    opens com.grading.models to javafx.base;
    opens com.grading.dto.courseStatistics to javafx.base;
    opens com.grading.dto.transcript to javafx.base;
    opens com.grading.dto.transcriptLine to javafx.base;

    exports com.grading;
}
