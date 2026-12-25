package com.grading.ui.viewcontroller.instructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.grading.config.ControllerConfig;
import com.grading.dto.Assessment.AssessmentUpdate;
import com.grading.dto.Assessment.CreateAssessmentRequest;
import com.grading.dto.Enrollment.EnrollmentFilter;
import com.grading.dto.Enrollment.EnrollmentOrderBy;
import com.grading.dto.Mark.CreateMarkRequest;
import com.grading.dto.Mark.MarkUpdate;
import com.grading.models.Assessment;
import com.grading.models.Course;
import com.grading.models.Enrollment;
import com.grading.models.Mark;
import com.grading.models.Student;
import com.grading.models.User;
import com.grading.models.enums.AssessmentType;
import com.grading.repo.ICsvSerializable;
import com.grading.ui.AlertHelper;
import com.grading.ui.SceneNavigator;
import com.grading.ui.SearchableComboBox;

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

public class InstructorDashboardController {

    @FXML private Label userNameLabel, userEmailLabel, selectedCourseLabel;
    @FXML private Button navMarksBtn, navAssessmentsBtn, navReportsBtn, themeToggleBtn;
    @FXML private VBox marksPane, assessmentsPane, reportsPane;

    @FXML private TableView<Course> coursesTable;
    @FXML private TableColumn<Course, String> courseCodeCol, courseTitleCol;

    @FXML private TableView<Enrollment> enrollmentsTable;
    @FXML private TableColumn<Enrollment, String> enrStudentNameCol, enrStatusCol, enrTotalGradeCol, enrDateCol;
    @FXML private TextField studentSearchField;

    @FXML private TableView<Mark> marksTable;
    @FXML private TableColumn<Mark, String> markTypeCol, markAssessmentCol, markGradeCol;
    @FXML private ComboBox<Assessment> markAssessmentBox;
    @FXML private TextField markGradeField;

    @FXML private TableView<Assessment> assessmentsTable;
    @FXML private TableColumn<Assessment, String> assTypeCol, assTitleCol, assMaxCol;
    @FXML private ComboBox<AssessmentType> assTypeBox;
    @FXML private TextField assTitleField, assMaxField;

    private final Map<String, String> studentNames = new HashMap<>();
    private final Map<String, String> assessmentTitles = new HashMap<>();
    private List<Enrollment> courseEnrollments = new ArrayList<>();

    @FXML
    public void initialize() {
        User current = ControllerConfig.auth.getCurrentUser();
        if (current != null) {
            userNameLabel.setText(current.getName());
            userEmailLabel.setText(current.getEmail());
        }

        assTypeBox.setItems(FXCollections.observableArrayList(AssessmentType.values()));
        markAssessmentBox.setConverter(new StringConverter<>() {
            @Override public String toString(Assessment a) {
                return a == null ? "" : "[" + a.getType() + "] " + a.getTitle() + " (/" + a.getMaxGrade() + ")";
            }
            @Override public Assessment fromString(String s) { return null; }
        });

        setupTables();
        setupListeners();
        studentSearchField.textProperty().addListener((o, oldV, newV) -> applyStudentFilter());
        updateThemeButtonText();
        refreshCourses();
    }

    private void switchPane(VBox activePane, Button activeBtn) {
        VBox[] panes = {marksPane, assessmentsPane, reportsPane};
        Button[] btns = {navMarksBtn, navAssessmentsBtn, navReportsBtn};
        for (VBox p : panes) {
            boolean show = (p == activePane);
            p.setVisible(show);
            p.setManaged(show);
        }
        for (Button b : btns) {
            b.getStyleClass().setAll(b == activeBtn ? "nav-btn-active" : "nav-btn");
        }
    }

    @FXML private void showMarksPane() { switchPane(marksPane, navMarksBtn); }
    @FXML private void showAssessmentsPane() { switchPane(assessmentsPane, navAssessmentsBtn); }
    @FXML private void showReportsPane() { switchPane(reportsPane, navReportsBtn); }

    private void setupTables() {
        courseCodeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCode()));
        courseTitleCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitle()));

        enrStudentNameCol.setCellValueFactory(d -> {
            String sid = d.getValue().getStudentId().toString();
            return new SimpleStringProperty(studentNames.getOrDefault(sid, sid));
        });
        enrStatusCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getStatus())));
        enrTotalGradeCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f", d.getValue().getStudentGrade())));
        enrDateCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getRegistrationDate())));

        markTypeCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getAssessmentType())));
        markAssessmentCol.setCellValueFactory(d -> {
            String aid = d.getValue().getAssessmentId().toString();
            return new SimpleStringProperty(assessmentTitles.getOrDefault(aid, aid));
        });
        markGradeCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f", d.getValue().getGrade())));

        assTypeCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getType())));
        assTitleCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitle()));
        assMaxCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getMaxGrade())));
    }

    private void setupListeners() {
        coursesTable.getSelectionModel().selectedItemProperty().addListener((obs, o, course) -> {
            if (course != null) {
                selectedCourseLabel.setText(course.getCode() + " — " + course.getTitle());
                loadCourseData(course);
            }
        });

        enrollmentsTable.getSelectionModel().selectedItemProperty().addListener((obs, o, enr) -> {
            if (enr != null) {
                loadMarks(enr);
            } else {
                marksTable.getItems().clear();
            }
        });

        marksTable.getSelectionModel().selectedItemProperty().addListener((obs, o, m) -> {
            if (m != null) {
                markGradeField.setText(String.valueOf(m.getGrade()));
            }
        });

        assessmentsTable.getSelectionModel().selectedItemProperty().addListener((obs, o, a) -> {
            if (a != null) {
                assTypeBox.setValue(a.getType());
                assTitleField.setText(a.getTitle());
                assMaxField.setText(String.valueOf(a.getMaxGrade()));
            }
        });
    }

    @FXML
    private void refreshCourses() {
        try {
            List<Course> courses = ControllerConfig.instructors.getMyCourses();
            coursesTable.setItems(FXCollections.observableArrayList(courses));
            if (!courses.isEmpty()) {
                coursesTable.getSelectionModel().selectFirst();
            }
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    private void loadCourseData(Course course) {
        try {
            String courseId = course.getId();
            studentNames.clear();
            for (Student s : ControllerConfig.instructors.getStudentsInMyCourse(courseId)) {
                studentNames.put(s.getId(), s.getName());
            }

            List<Assessment> all = new ArrayList<>();
            all.addAll(ControllerConfig.exams.getAll(courseId));
            all.addAll(ControllerConfig.assignments.getAll(courseId));
            all.addAll(ControllerConfig.projects.getAll(courseId));

            assessmentTitles.clear();
            for (Assessment a : all) {
                assessmentTitles.put(idOf(a), a.getTitle() + " (max " + a.getMaxGrade() + ")");
            }
            assessmentsTable.setItems(FXCollections.observableArrayList(all));
            markAssessmentBox.setItems(FXCollections.observableArrayList(all));

            courseEnrollments = ControllerConfig.enrollments.getAll(
                    new EnrollmentFilter(null, courseId, null, null),
                    new EnrollmentOrderBy(false, true));
            applyStudentFilter();
            marksTable.getItems().clear();
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    private void applyStudentFilter() {
        List<Enrollment> filtered = SearchableComboBox.filterList(courseEnrollments, studentSearchField.getText(),
                e -> studentNames.getOrDefault(e.getStudentId().toString(), "") + " " + e.getStatus());
        enrollmentsTable.setItems(FXCollections.observableArrayList(filtered));
    }

    private void loadMarks(Enrollment enrollment) {
        try {
            List<Mark> marks = ControllerConfig.marks.getAll(enrollment.getId());
            marksTable.setItems(FXCollections.observableArrayList(marks));
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    private void reloadAndReselectEnrollment(Course course, String enrollmentId) {
        loadCourseData(course);
        if (enrollmentId == null) return;
        for (Enrollment e : enrollmentsTable.getItems()) {
            if (enrollmentId.equals(e.getId())) {
                enrollmentsTable.getSelectionModel().select(e);
                break;
            }
        }
    }

    @FXML
    private void handleAddMark() {
        Enrollment enr = enrollmentsTable.getSelectionModel().getSelectedItem();
        Assessment ass = markAssessmentBox.getValue();
        if (enr == null || ass == null) {
            AlertHelper.showError("Selection", "Select an enrollment and an assessment.");
            return;
        }
        try {
            double grade = Double.parseDouble(markGradeField.getText().trim());
            ControllerConfig.marks.create(new CreateMarkRequest(enr.getId(), idOf(ass), ass.getType(), grade));
            markGradeField.clear();
            Course c = coursesTable.getSelectionModel().getSelectedItem();
            reloadAndReselectEnrollment(c, enr.getId());
            AlertHelper.showInfo("Success", "Mark added.");
        } catch (NumberFormatException e) {
            AlertHelper.showError("Validation", "Grade must be a valid number.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleUpdateMark() {
        Mark selected = marksTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Selection", "Select a mark first.");
            return;
        }
        try {
            String enrId = selected.getEnrollmentId().toString();
            double grade = Double.parseDouble(markGradeField.getText().trim());
            ControllerConfig.marks.update(selected.getId(), new MarkUpdate(grade));
            Course c = coursesTable.getSelectionModel().getSelectedItem();
            reloadAndReselectEnrollment(c, enrId);
            AlertHelper.showInfo("Success", "Mark updated.");
        } catch (NumberFormatException e) {
            AlertHelper.showError("Validation", "Grade must be a valid number.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleDeleteMark() {
        Mark selected = marksTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        try {
            String enrId = selected.getEnrollmentId().toString();
            ControllerConfig.marks.delete(selected.getId());
            Course c = coursesTable.getSelectionModel().getSelectedItem();
            reloadAndReselectEnrollment(c, enrId);
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleAddAssessment() {
        Course course = coursesTable.getSelectionModel().getSelectedItem();
        AssessmentType type = assTypeBox.getValue();
        if (course == null || type == null || assTitleField.getText().isBlank()) {
            AlertHelper.showError("Validation", "Select a course, assessment type, and enter a title.");
            return;
        }
        try {
            int maxGrade = Integer.parseInt(assMaxField.getText().trim());
            CreateAssessmentRequest req = new CreateAssessmentRequest(course.getId(), assTitleField.getText().trim(), maxGrade);
            switch (type) {
                case EXAM -> ControllerConfig.exams.create(req);
                case ASSIGNMENT -> ControllerConfig.assignments.create(req);
                case PROJECT -> ControllerConfig.projects.create(req);
            }
            assTitleField.clear();
            assMaxField.clear();
            loadCourseData(course);
            AlertHelper.showInfo("Success", "Assessment created.");
        } catch (NumberFormatException e) {
            AlertHelper.showError("Validation", "Max grade must be an integer.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleUpdateAssessment() {
        Course course = coursesTable.getSelectionModel().getSelectedItem();
        Assessment selected = assessmentsTable.getSelectionModel().getSelectedItem();
        if (course == null || selected == null) {
            AlertHelper.showError("Selection", "Select an assessment to update.");
            return;
        }
        try {
            String title = assTitleField.getText().isBlank() ? null : assTitleField.getText().trim();
            Integer maxGrade = assMaxField.getText().isBlank() ? null : Integer.parseInt(assMaxField.getText().trim());
            AssessmentUpdate dto = new AssessmentUpdate(title, maxGrade);
            String id = idOf(selected);
            switch (selected.getType()) {
                case EXAM -> ControllerConfig.exams.update(id, dto);
                case ASSIGNMENT -> ControllerConfig.assignments.update(id, dto);
                case PROJECT -> ControllerConfig.projects.update(id, dto);
            }
            loadCourseData(course);
            AlertHelper.showInfo("Success", "Assessment updated.");
        } catch (NumberFormatException e) {
            AlertHelper.showError("Validation", "Max grade must be an integer.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleDeleteAssessment() {
        Course course = coursesTable.getSelectionModel().getSelectedItem();
        Assessment selected = assessmentsTable.getSelectionModel().getSelectedItem();
        if (course == null || selected == null) return;
        try {
            String id = idOf(selected);
            switch (selected.getType()) {
                case EXAM -> ControllerConfig.exams.delete(id);
                case ASSIGNMENT -> ControllerConfig.assignments.delete(id);
                case PROJECT -> ControllerConfig.projects.delete(id);
            }
            loadCourseData(course);
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    private String idOf(Assessment a) {
        return ((ICsvSerializable) a).getId();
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
