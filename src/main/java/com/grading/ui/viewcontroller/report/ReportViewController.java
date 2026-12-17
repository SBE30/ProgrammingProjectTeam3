package com.grading.ui.viewcontroller.report;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.grading.config.ControllerConfig;
import com.grading.config.SessionConfig;
import com.grading.dto.courseStatistics.CourseStatistics;
import com.grading.models.Course;
import com.grading.models.Enrollment;
import com.grading.models.Student;
import com.grading.models.enums.Grade;
import com.grading.models.enums.Role;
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
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

public class ReportViewController {

    @FXML private ComboBox<Course> statsCourseBox, topCourseBox, riskCourseBox;
    @FXML private Label statCountLabel, statAvgLabel, statHighLabel, statLowLabel, statPassLabel;
    @FXML private TextArea distributionArea;

    @FXML private TextField topNField, riskThresholdField;
    @FXML private Button topOverallBtn, riskOverallBtn;

    @FXML private TableView<String[]> topTable, riskTable;
    @FXML private TableColumn<String[], String> topCol1, topCol2, topCol3;
    @FXML private TableColumn<String[], String> riskCol1, riskCol2, riskCol3;

    private final Map<String, String> courseLabels = new HashMap<>();

    @FXML
    public void initialize() {
        Role role = SessionConfig.session.getRole();
        boolean isAdmin = (role == Role.ADMINISTRATOR);
        topOverallBtn.setVisible(isAdmin);
        topOverallBtn.setManaged(isAdmin);
        riskOverallBtn.setVisible(isAdmin);
        riskOverallBtn.setManaged(isAdmin);

        StringConverter<Course> courseConverter = new StringConverter<>() {
            @Override public String toString(Course c) { return c == null ? "" : c.getCode() + " - " + c.getTitle(); }
            @Override public Course fromString(String s) { return null; }
        };
        statsCourseBox.setConverter(courseConverter);
        topCourseBox.setConverter(courseConverter);
        riskCourseBox.setConverter(courseConverter);

        topCol1.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[0]));
        topCol2.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[1]));
        topCol3.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[2]));

        riskCol1.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[0]));
        riskCol2.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[1]));
        riskCol3.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[2]));

        loadCourses(isAdmin);
    }

    private void loadCourses(boolean isAdmin) {
        try {
            List<Course> courses = isAdmin ? ControllerConfig.courses.getAll() : ControllerConfig.instructors.getMyCourses();
            courseLabels.clear();
            for (Course c : courses) courseLabels.put(c.getId(), c.getCode() + " - " + c.getTitle());
            statsCourseBox.setItems(FXCollections.observableArrayList(courses));
            topCourseBox.setItems(FXCollections.observableArrayList(courses));
            riskCourseBox.setItems(FXCollections.observableArrayList(courses));
            if (!courses.isEmpty()) {
                statsCourseBox.getSelectionModel().selectFirst();
                topCourseBox.getSelectionModel().selectFirst();
                riskCourseBox.getSelectionModel().selectFirst();
            }
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleLoadStats() {
        Course course = statsCourseBox.getValue();
        if (course == null) return;
        try {
            CourseStatistics stats = ControllerConfig.reports.getCourseStatistics(course.getId());
            statCountLabel.setText(String.valueOf(stats.getStudentCount()));
            statAvgLabel.setText(String.format("%.2f", stats.getAverage()));
            statHighLabel.setText(String.format("%.1f", stats.getHighest()));
            statLowLabel.setText(String.format("%.1f", stats.getLowest()));
            statPassLabel.setText(String.format("%.1f%%", stats.getPassRate()));

            StringBuilder sb = new StringBuilder();
            for (Map.Entry<Grade, Integer> entry : stats.getDistribution().entrySet()) {
                sb.append(String.format("%-4s : %d%n", entry.getKey(), entry.getValue()));
            }
            distributionArea.setText(sb.toString());
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleTopInCourse() {
        Course course = topCourseBox.getValue();
        if (course == null) return;
        try {
            int n = Integer.parseInt(topNField.getText().trim());
            List<Enrollment> list = ControllerConfig.reports.getTopStudents(course.getId(), n);
            List<String[]> rows = new ArrayList<>();
            for (Enrollment e : list) {
                rows.add(new String[]{
                        e.getStudentId().toString(),
                        String.format("%.1f", e.getStudentGrade()),
                        "Status: " + e.getStatus()
                });
            }
            topTable.setItems(FXCollections.observableArrayList(rows));
        } catch (NumberFormatException e) {
            AlertHelper.showError("Validation", "N must be an integer.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleTopOverall() {
        try {
            int n = Integer.parseInt(topNField.getText().trim());
            List<Student> list = ControllerConfig.reports.getTopStudents(n);
            List<String[]> rows = new ArrayList<>();
            for (Student s : list) {
                rows.add(new String[]{
                        s.getName() + " (" + s.getEmail() + ")",
                        String.format("GPA %.2f", s.getGpa()),
                        String.valueOf(s.getDepartment())
                });
            }
            topTable.setItems(FXCollections.observableArrayList(rows));
        } catch (NumberFormatException e) {
            AlertHelper.showError("Validation", "N must be an integer.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleRiskInCourse() {
        Course course = riskCourseBox.getValue();
        if (course == null) return;
        try {
            double threshold = Double.parseDouble(riskThresholdField.getText().trim());
            List<Enrollment> list = ControllerConfig.reports.getAtRisk(course.getId(), threshold);
            populateRiskRows(list);
        } catch (NumberFormatException e) {
            AlertHelper.showError("Validation", "Threshold must be a number.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleRiskOverall() {
        try {
            double threshold = Double.parseDouble(riskThresholdField.getText().trim());
            List<Enrollment> list = ControllerConfig.reports.getAtRisk(threshold);
            populateRiskRows(list);
        } catch (NumberFormatException e) {
            AlertHelper.showError("Validation", "Threshold must be a number.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    private void populateRiskRows(List<Enrollment> list) {
        List<String[]> rows = new ArrayList<>();
        for (Enrollment e : list) {
            String cid = e.getCourseId().toString();
            rows.add(new String[]{
                    e.getStudentId().toString(),
                    courseLabels.getOrDefault(cid, cid),
                    String.format("%.1f", e.getStudentGrade())
            });
        }
        riskTable.setItems(FXCollections.observableArrayList(rows));
    }

    @FXML
    private void handleBack() {
        Role role = SessionConfig.session.getRole();
        if (role == Role.ADMINISTRATOR) {
            SceneNavigator.showAdminDashboard();
        } else if (role == Role.INSTRUCTOR) {
            SceneNavigator.showInstructorDashboard();
        } else {
            SceneNavigator.showLogin();
        }
    }

    @FXML
    private void handleLogout() {
        ControllerConfig.auth.logout();
        SceneNavigator.showLogin();
    }
}
