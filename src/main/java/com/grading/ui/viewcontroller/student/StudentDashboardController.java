package com.grading.ui.viewcontroller.student;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.grading.config.ControllerConfig;
import com.grading.dto.Student.StudentUpdate;
import com.grading.dto.transcript.Transcript;
import com.grading.dto.transcriptLine.TranscriptLine;
import com.grading.models.Assessment;
import com.grading.models.Course;
import com.grading.models.Enrollment;
import com.grading.models.Mark;
import com.grading.models.Student;
import com.grading.models.enums.Department;
import com.grading.repo.ICsvSerializable;
import com.grading.ui.AlertHelper;
import com.grading.ui.SceneNavigator;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class StudentDashboardController {

    @FXML private Label userNameLabel, userEmailLabel, gpaValueLabel, creditsValueLabel, coursesCountLabel, studentIdBadge, marksSectionLabel;
    @FXML private Button navCoursesBtn, navTranscriptBtn, navProfileBtn, themeToggleBtn;
    @FXML private VBox coursesPane, transcriptPane, profilePane;

    @FXML private ComboBox<Course> availableCoursesBox;
    @FXML private TableView<Enrollment> enrollmentsTable;
    @FXML private TableColumn<Enrollment, String> enrCourseCol, enrDateCol, enrStatusCol, enrGradeCol;

    @FXML private TableView<Mark> courseMarksTable;
    @FXML private TableColumn<Mark, String> cmTypeCol, cmTitleCol, cmGradeCol;

    @FXML private TableView<TranscriptLine> transcriptTable;
    @FXML private TableColumn<TranscriptLine, String> trCodeCol, trCreditsCol, trScoreCol, trGradeCol;

    @FXML private TextField profileIdField, profileEmailField, profileNameField, profilePhoneField;
    @FXML private ComboBox<Department> profileDeptBox;

    private final Map<String, String> courseLabels = new HashMap<>();
    private final Map<String, String> assessmentLabels = new HashMap<>();

    @FXML
    public void initialize() {
        profileDeptBox.setItems(FXCollections.observableArrayList(Department.values()));
        availableCoursesBox.setConverter(new StringConverter<>() {
            @Override public String toString(Course c) { return c == null ? "" : c.getCode() + " - " + c.getTitle(); }
            @Override public Course fromString(String s) { return null; }
        });

        setupTables();
        setupListeners();
        updateThemeButtonText();
        refreshAll();
    }

    private void switchPane(VBox activePane, Button activeBtn) {
        VBox[] panes = {coursesPane, transcriptPane, profilePane};
        Button[] btns = {navCoursesBtn, navTranscriptBtn, navProfileBtn};
        for (VBox p : panes) {
            boolean show = (p == activePane);
            p.setVisible(show);
            p.setManaged(show);
        }
        for (Button b : btns) {
            b.getStyleClass().setAll(b == activeBtn ? "nav-btn-active" : "nav-btn");
        }
    }

    @FXML private void showCoursesPane() { switchPane(coursesPane, navCoursesBtn); }
    @FXML private void showTranscriptPane() { switchPane(transcriptPane, navTranscriptBtn); }
    @FXML private void showProfilePane() { switchPane(profilePane, navProfileBtn); }

    private void setupTables() {
        enrCourseCol.setCellValueFactory(d -> {
            String cid = d.getValue().getCourseId().toString();
            return new SimpleStringProperty(courseLabels.getOrDefault(cid, cid));
        });
        enrDateCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getRegistrationDate())));
        enrStatusCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getStatus())));
        enrGradeCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f", d.getValue().getStudentGrade())));

        cmTypeCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getAssessmentType())));
        cmTitleCol.setCellValueFactory(d -> {
            Assessment a = d.getValue().getAssessment();
            if (a != null) {
                return new SimpleStringProperty(a.getTitle() + " (max " + a.getMaxGrade() + ")");
            }
            return new SimpleStringProperty(d.getValue().getAssessmentId().toString());
        });
        cmGradeCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f", d.getValue().getGrade())));

        trCodeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCourseCode()));
        trCreditsCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getCreditHours())));
        trScoreCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f", d.getValue().getStudentGrade())));
        trGradeCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getGrade())));
    }

    private void setupListeners() {
        enrollmentsTable.getSelectionModel().selectedItemProperty().addListener((obs, o, enr) -> {
            if (enr != null) {
                loadCourseMarks(enr);
            } else {
                courseMarksTable.getItems().clear();
            }
        });
    }

    private void loadCourseMarks(Enrollment enrollment) {
        try {
            String courseId = enrollment.getCourseId().toString();
            String label = courseLabels.getOrDefault(courseId, courseId);
            marksSectionLabel.setText("Marks Breakdown — " + label);

            enrollment.loadRelations();
            for (Mark m : enrollment.getMarks()) {
                m.loadRelations();
            }
            courseMarksTable.setItems(FXCollections.observableArrayList(enrollment.getMarks()));
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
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
            userNameLabel.setText(current.getName());
            userEmailLabel.setText(current.getEmail());
            studentIdBadge.setText(current.getId());
            profileIdField.setText(current.getId());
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
            coursesCountLabel.setText(String.valueOf(myEnrollments.size()));
            enrollmentsTable.setItems(FXCollections.observableArrayList(myEnrollments));
            courseMarksTable.getItems().clear();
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
            // Use EnrollmentController.withdraw(enrollmentId) which enforces ownership & withdrawalDeadline
            ControllerConfig.enrollments.withdraw(selected.getId());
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
            userNameLabel.setText(updated.getName());
            AlertHelper.showInfo("Profile Updated", "Your profile changes have been saved.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleToggleTheme() {
        SceneNavigator.toggleDarkMode();
        updateThemeButtonText();
    }

    private void updateThemeButtonText() {
        if (themeToggleBtn != null) {
            themeToggleBtn.setText(SceneNavigator.isDarkMode() ? "Light Mode" : "Dark Mode");
        }
    }

    @FXML
    private void handleLogout() {
        ControllerConfig.auth.logout();
        SceneNavigator.showLogin();
    }
}
