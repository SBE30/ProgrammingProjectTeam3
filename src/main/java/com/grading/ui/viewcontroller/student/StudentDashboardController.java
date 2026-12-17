package com.grading.ui.viewcontroller.student;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.grading.config.ControllerConfig;
import com.grading.dto.Student.StudentUpdate;
import com.grading.dto.transcript.Transcript;
import com.grading.dto.transcriptLine.TranscriptLine;
import com.grading.models.Course;
import com.grading.models.Enrollment;
import com.grading.models.Student;
import com.grading.models.enums.Department;
import com.grading.ui.AlertHelper;
import com.grading.ui.SceneNavigator;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

public class StudentDashboardController {

    @FXML private Label userLabel, gpaValueLabel, creditsValueLabel;

    @FXML private ComboBox<Course> availableCoursesBox;
    @FXML private TableView<Enrollment> enrollmentsTable;
    @FXML private TableColumn<Enrollment, String> enrCourseCol, enrDateCol, enrStatusCol, enrGradeCol;

    @FXML private TableView<TranscriptLine> transcriptTable;
    @FXML private TableColumn<TranscriptLine, String> trCodeCol, trCreditsCol, trScoreCol, trGradeCol;

    @FXML private TextField profileEmailField, profileNameField, profilePhoneField;
    @FXML private ComboBox<Department> profileDeptBox;

    private final Map<String, String> courseLabels = new HashMap<>();

    @FXML
    public void initialize() {
        profileDeptBox.setItems(FXCollections.observableArrayList(Department.values()));
        availableCoursesBox.setConverter(new StringConverter<>() {
            @Override public String toString(Course c) { return c == null ? "" : c.getCode() + " - " + c.getTitle(); }
            @Override public Course fromString(String s) { return null; }
        });

        setupTables();
        refreshAll();
    }

    private void setupTables() {
        enrCourseCol.setCellValueFactory(d -> {
            String cid = d.getValue().getCourseId().toString();
            return new SimpleStringProperty(courseLabels.getOrDefault(cid, cid));
        });
        enrDateCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getRegistrationDate())));
        enrStatusCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getStatus())));
        enrGradeCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f", d.getValue().getStudentGrade())));

        trCodeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCourseCode()));
        trCreditsCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getCreditHours())));
        trScoreCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f", d.getValue().getStudentGrade())));
        trGradeCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getGrade())));
    }

    @FXML
    private void refreshAll() {
        loadProfile();
        loadCoursesAndEnrollments();
        refreshTranscript();
    }

    private void loadProfile() {
        Student current = (Student) ControllerConfig.auth.getCurrentUser();
        if (current != null) {
            userLabel.setText(current.getName() + " (" + current.getEmail() + ")");
            profileEmailField.setText(current.getEmail());
            profileNameField.setText(current.getName());
            profilePhoneField.setText(current.getPhone());
            profileDeptBox.setValue(current.getDepartment());
        }
    }

    private void loadCoursesAndEnrollments() {
        try {
            List<Course> courses = ControllerConfig.courses.getAll();
            courseLabels.clear();
            for (Course c : courses) courseLabels.put(c.getId(), c.getCode() + " - " + c.getTitle());
            availableCoursesBox.setItems(FXCollections.observableArrayList(courses));

            List<Enrollment> myEnrollments = ControllerConfig.students.getMyEnrollments();
            enrollmentsTable.setItems(FXCollections.observableArrayList(myEnrollments));
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void refreshTranscript() {
        try {
            Transcript t = ControllerConfig.students.getMyTranscript();
            gpaValueLabel.setText(String.format("%.2f", t.getGpa()));
            creditsValueLabel.setText(String.valueOf(t.getTotalCreditHours()));
            transcriptTable.setItems(FXCollections.observableArrayList(t.getLines()));
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleRegisterCourse() {
        Course course = availableCoursesBox.getValue();
        if (course == null) {
            AlertHelper.showError("Selection", "Select a course first.");
            return;
        }
        try {
            ControllerConfig.students.registerForCourse(course.getId());
            refreshAll();
            AlertHelper.showInfo("Registered", "Successfully registered in " + course.getCode() + ".");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleWithdrawCourse() {
        Enrollment selected = enrollmentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Selection", "Select an enrollment to withdraw from.");
            return;
        }
        if (!AlertHelper.confirm("Withdraw", "Withdraw from this course?")) return;
        try {
            ControllerConfig.students.withdrawFromCourse(selected.getCourseId().toString());
            refreshAll();
            AlertHelper.showInfo("Withdrawn", "Course withdrawn successfully.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleUpdateProfile() {
        try {
            Student updated = ControllerConfig.students.updateMyProfile(new StudentUpdate(
                    profileNameField.getText().trim(), profilePhoneField.getText().trim(), profileDeptBox.getValue()));
            userLabel.setText(updated.getName() + " (" + updated.getEmail() + ")");
            AlertHelper.showInfo("Profile Updated", "Your profile changes have been saved.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleLogout() {
        ControllerConfig.auth.logout();
        SceneNavigator.showLogin();
    }
}
