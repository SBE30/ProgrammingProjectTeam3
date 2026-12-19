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

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class ReportViewController {

    @FXML private Button navStatsBtn, navTopBtn, navRiskBtn;
    @FXML private VBox statsPane, topPane, riskPane;

    @FXML private ComboBox<Course> statsCourseBox, topCourseBox, riskCourseBox;
    @FXML private Label statCountLabel, statAvgLabel, statHighLabel, statLowLabel, statPassLabel;
    @FXML private BarChart<String, Number> gradeBarChart;
    @FXML private TextArea distributionArea;

    @FXML private TextField topNField, riskThresholdField;
    @FXML private Button topOverallBtn, riskOverallBtn;

    @FXML private TableView<String[]> topTable, riskTable;
    @FXML private TableColumn<String[], String> topCol1, topCol2, topCol3;
    @FXML private TableColumn<String[], String> riskCol1, riskCol2, riskCol3;

    private final Map<String, String> courseLabels = new HashMap<>();
    private final Map<String, String> studentNames = new HashMap<>();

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

        loadCoursesAndStudents(isAdmin);
    }

    private void switchPane(VBox activePane, Button activeBtn) {
        VBox[] panes = {statsPane, topPane, riskPane};
        Button[] btns = {navStatsBtn, navTopBtn, navRiskBtn};
        for (VBox p : panes) {
            boolean show = (p == activePane);
            p.setVisible(show);
            p.setManaged(show);
        }
        for (Button b : btns) {
            b.getStyleClass().setAll(b == activeBtn ? "btn-primary" : "btn-secondary");
        }
    }

    @FXML private void showStatsPane() { switchPane(statsPane, navStatsBtn); }
    @FXML private void showTopPane() { switchPane(topPane, navTopBtn); }
    @FXML private void showRiskPane() { switchPane(riskPane, navRiskBtn); }

    @FXML
    private void handleRefresh() {
        boolean isAdmin = (SessionConfig.session.getRole() == Role.ADMINISTRATOR);
        loadCoursesAndStudents(isAdmin);
    }

    private void loadCoursesAndStudents(boolean isAdmin) {
        try {
            List<Course> courses = isAdmin ? ControllerConfig.courses.getAll() : ControllerConfig.instructors.getMyCourses();
            courseLabels.clear();
            studentNames.clear();

            for (Course c : courses) {
                courseLabels.put(c.getId(), c.getCode() + " - " + c.getTitle());
                if (!isAdmin) {
                    for (Student s : ControllerConfig.instructors.getStudentsInMyCourse(c.getId())) {
                        studentNames.put(s.getId(), s.getName());
                    }
                }
            }
            if (isAdmin) {
                for (Student s : ControllerConfig.students.getAll()) {
                    studentNames.put(s.getId(), s.getName());
                }
            }

            statsCourseBox.setItems(FXCollections.observableArrayList(courses));
            topCourseBox.setItems(FXCollections.observableArrayList(courses));
            riskCourseBox.setItems(FXCollections.observableArrayList(courses));
            if (!courses.isEmpty()) {
                statsCourseBox.getSelectionModel().selectFirst();
                topCourseBox.getSelectionModel().selectFirst();
                riskCourseBox.getSelectionModel().selectFirst();
                handleLoadStats();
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

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            StringBuilder sb = new StringBuilder();
            int maxCount = Math.max(1, stats.getDistribution().values().stream().mapToInt(Integer::intValue).max().orElse(1));
            for (Grade g : Grade.values()) {
                int count = stats.getDistribution().getOrDefault(g, 0);
                series.getData().add(new XYChart.Data<>(g.name(), count));
                // Scale text bar to max 14 hashes so large datasets (2000 students) fit cleanly
                int bars = count == 0 ? 0 : Math.max(1, (int) Math.round((count * 14.0) / maxCount));
                sb.append(String.format("%-3s | %-14s (%d)%n", g.name(), "#".repeat(bars), count));
            }
            gradeBarChart.getData().setAll(series);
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
                String sid = e.getStudentId().toString();
                rows.add(new String[]{
                        studentNames.getOrDefault(sid, sid),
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
            String sid = e.getStudentId().toString();
            String cid = e.getCourseId().toString();
            rows.add(new String[]{
                    studentNames.getOrDefault(sid, sid),
                    courseLabels.getOrDefault(cid, cid),
                    String.format("%.1f", e.getStudentGrade())
            });
        }
        riskTable.setItems(FXCollections.observableArrayList(rows));
    }
}
