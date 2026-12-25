package com.grading.ui.viewcontroller.admin;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.grading.config.ControllerConfig;
import com.grading.dto.Administrator.AdministratorUpdate;
import com.grading.dto.Administrator.CreateAdministratorRequest;
import com.grading.dto.Course.CourseUpdate;
import com.grading.dto.Course.CreateCourseRequest;
import com.grading.dto.Enrollment.EnrollmentUpdate;
import com.grading.dto.Instructor.CreateInstructorRequest;
import com.grading.dto.Instructor.InstructorUpdate;
import com.grading.dto.Student.CreateStudentRequest;
import com.grading.dto.Student.StudentFilter;
import com.grading.dto.Student.StudentOrderBy;
import com.grading.dto.Student.StudentUpdate;
import com.grading.dto.StudentSemester.CreateStudentSemesterRequest;
import com.grading.dto.transcript.Transcript;
import com.grading.dto.transcriptLine.TranscriptLine;
import com.grading.models.Administrator;
import com.grading.models.Course;
import com.grading.models.Enrollment;
import com.grading.models.Instructor;
import com.grading.models.Student;
import com.grading.models.StudentSemester;
import com.grading.models.User;
import com.grading.models.enums.Department;
import com.grading.models.enums.EnrollmentStatus;
import com.grading.models.enums.Semester;
import com.grading.models.enums.Title;
import com.grading.ui.AlertHelper;
import com.grading.ui.SceneNavigator;
import com.grading.ui.SearchableComboBox;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class AdminDashboardController {

    @FXML private Label userNameLabel, userEmailLabel;
    @FXML private Label kpiStudentsLabel, kpiCoursesLabel, kpiAtRiskLabel;

    // Sidebar nav & panes
    @FXML private Button navStudentsBtn, navInstructorsBtn, navAdminsBtn, navCoursesBtn, navEnrollmentsBtn, navReportsBtn, themeToggleBtn;
    @FXML private VBox studentsPane, instructorsPane, adminsPane, coursesPane, enrollmentsPane, reportsPane;

    // Students
    @FXML private TextField studentSearchField;
    @FXML private ComboBox<Department> studentFilterDeptBox;
    @FXML private TableView<Student> studentsTable;
    @FXML private TableColumn<Student, String> stuNameCol, stuEmailCol, stuPhoneCol, stuDeptCol, stuGpaCol, stuCreditsCol;
    @FXML private TextField stuNameField, stuEmailField, stuPhoneField;
    @FXML private PasswordField stuPassField;
    @FXML private ComboBox<Department> stuDeptBox;

    // Instructors
    @FXML private TextField instructorSearchField;
    @FXML private TableView<Instructor> instructorsTable;
    @FXML private TableColumn<Instructor, String> instNameCol, instEmailCol, instPhoneCol, instTitleCol, instDeptCol, instCoursesCol;
    @FXML private TextField instNameField, instEmailField, instPhoneField;
    @FXML private PasswordField instPassField;
    @FXML private ComboBox<Title> instTitleBox;
    @FXML private ComboBox<Department> instDeptBox;

    // Admins
    @FXML private TableView<Administrator> adminsTable;
    @FXML private TableColumn<Administrator, String> adminNameCol, adminEmailCol, adminPhoneCol;
    @FXML private TextField adminNameField, adminEmailField, adminPhoneField;
    @FXML private PasswordField adminPassField;

    // Courses
    @FXML private TextField courseSearchField;
    @FXML private TableView<Course> coursesTable;
    @FXML private TableColumn<Course, String> courseCodeCol, courseTitleCol, courseCreditsCol, courseDeadlineCol, courseInstructorCol;
    @FXML private TextField courseCodeField, courseTitleField, courseCreditsField;
    @FXML private DatePicker courseDeadlinePicker;
    @FXML private ComboBox<Instructor> assignInstructorBox;

    // Semesters & Enrollments
    @FXML private Label enrollmentsHeaderLabel;
    @FXML private TextField semesterSearchField, enrollmentSearchField;
    @FXML private TableView<StudentSemester> semestersTable;
    @FXML private TableColumn<StudentSemester, String> semStudentCol, semYearCol, semTermCol, semGpaCol, semCreditsCol;
    @FXML private ComboBox<EnrollmentStatus> enrStatusBox;
    @FXML private TableView<Enrollment> enrollmentsTable;
    @FXML private TableColumn<Enrollment, String> enrStudentCol, enrCourseCol, enrDateCol, enrStatusCol, enrGradeCol;

    private final Map<String, String> studentNames = new HashMap<>();
    private final Map<String, String> instructorNames = new HashMap<>();
    private final Map<String, String> instructorCoursesMap = new HashMap<>();
    private final Map<String, String> courseLabels = new HashMap<>();

    private List<Student> allStudents = new ArrayList<>();
    private List<Instructor> allInstructors = new ArrayList<>();
    private List<Course> allCourses = new ArrayList<>();
    private List<StudentSemester> allSemesters = new ArrayList<>();
    private List<Enrollment> allEnrollments = new ArrayList<>();

    @FXML
    public void initialize() {
        User current = ControllerConfig.auth.getCurrentUser();
        if (current != null) {
            userNameLabel.setText(current.getName());
            userEmailLabel.setText(current.getEmail());
        }

        setupEnums();
        setupTables();
        setupSelectionListeners();
        setupSearchListeners();
        updateThemeButtonText();
        refreshAll();
    }

    private void switchPane(VBox activePane, Button activeBtn) {
        VBox[] panes = {studentsPane, instructorsPane, adminsPane, coursesPane, enrollmentsPane, reportsPane};
        Button[] btns = {navStudentsBtn, navInstructorsBtn, navAdminsBtn, navCoursesBtn, navEnrollmentsBtn, navReportsBtn};
        for (VBox p : panes) {
            boolean show = (p == activePane);
            p.setVisible(show);
            p.setManaged(show);
        }
        for (Button b : btns) {
            b.getStyleClass().removeAll("nav-btn", "nav-btn-active");
            b.getStyleClass().add(b == activeBtn ? "nav-btn-active" : "nav-btn");
        }
    }

    @FXML private void showStudentsPane() { switchPane(studentsPane, navStudentsBtn); }
    @FXML private void showInstructorsPane() { switchPane(instructorsPane, navInstructorsBtn); }
    @FXML private void showAdminsPane() { switchPane(adminsPane, navAdminsBtn); }
    @FXML private void showCoursesPane() { switchPane(coursesPane, navCoursesBtn); }
    @FXML private void showEnrollmentsPane() { switchPane(enrollmentsPane, navEnrollmentsBtn); }
    @FXML private void showReportsPane() { switchPane(reportsPane, navReportsBtn); }

    private void setupEnums() {
        studentFilterDeptBox.setItems(FXCollections.observableArrayList(Department.values()));
        stuDeptBox.setItems(FXCollections.observableArrayList(Department.values()));
        instDeptBox.setItems(FXCollections.observableArrayList(Department.values()));
        instTitleBox.setItems(FXCollections.observableArrayList(Title.values()));
        enrStatusBox.setItems(FXCollections.observableArrayList(EnrollmentStatus.values()));
    }

    private void setupSearchListeners() {
        studentSearchField.textProperty().addListener((o, oldV, newV) -> applyStudentFilter());
        studentFilterDeptBox.valueProperty().addListener((o, oldV, newV) -> applyStudentFilter());
        instructorSearchField.textProperty().addListener((o, oldV, newV) -> applyInstructorFilter());
        courseSearchField.textProperty().addListener((o, oldV, newV) -> applyCourseFilter());
        semesterSearchField.textProperty().addListener((o, oldV, newV) -> applySemesterFilter());
        enrollmentSearchField.textProperty().addListener((o, oldV, newV) -> applyEnrollmentFilter());
    }

    private void applyStudentFilter() {
        Department dept = studentFilterDeptBox.getValue();
        List<Student> filtered = SearchableComboBox.filterList(allStudents, studentSearchField.getText(),
                s -> s.getName() + " " + s.getEmail() + " " + s.getPhone() + " " + s.getDepartment());
        if (dept != null) {
            filtered.removeIf(s -> s.getDepartment() != dept);
        }
        studentsTable.setItems(FXCollections.observableArrayList(filtered));
    }

    private void applyInstructorFilter() {
        List<Instructor> filtered = SearchableComboBox.filterList(allInstructors, instructorSearchField.getText(),
                i -> i.getName() + " " + i.getEmail() + " " + i.getDepartment() + " " + i.getTitle() + " "
                        + instructorCoursesMap.getOrDefault(i.getId(), ""));
        instructorsTable.setItems(FXCollections.observableArrayList(filtered));
    }

    private void applyCourseFilter() {
        List<Course> filtered = SearchableComboBox.filterList(allCourses, courseSearchField.getText(),
                c -> c.getCode() + " " + c.getTitle() + " "
                        + (c.getInstructorId() == null ? "unassigned" : instructorNames.getOrDefault(c.getInstructorId().toString(), "")));
        coursesTable.setItems(FXCollections.observableArrayList(filtered));
    }

    private void applySemesterFilter() {
        List<StudentSemester> filtered = SearchableComboBox.filterList(allSemesters, semesterSearchField.getText(),
                s -> studentNames.getOrDefault(s.getStudentId().toString(), "") + " " + s.getYear() + " " + s.getSemester());
        semestersTable.setItems(FXCollections.observableArrayList(filtered));
    }

    private void applyEnrollmentFilter() {
        StudentSemester selectedSem = semestersTable.getSelectionModel().getSelectedItem();
        List<Enrollment> base = allEnrollments;
        if (selectedSem != null) {
            String semId = selectedSem.getId();
            base = allEnrollments.stream()
                    .filter(e -> semId.equals(e.getStudentSemesterId().toString()))
                    .toList();
            String stuName = studentNames.getOrDefault(selectedSem.getStudentId().toString(), "");
            enrollmentsHeaderLabel.setText("Enrollments — " + stuName + " (" + selectedSem.getSemester() + " " + selectedSem.getYear() + ")");
        } else {
            enrollmentsHeaderLabel.setText("Enrollments");
        }
        List<Enrollment> filtered = SearchableComboBox.filterList(base, enrollmentSearchField.getText(),
                e -> studentNames.getOrDefault(e.getStudentId().toString(), "") + " "
                        + courseLabels.getOrDefault(e.getCourseId().toString(), "") + " " + e.getStatus());
        enrollmentsTable.setItems(FXCollections.observableArrayList(filtered));
    }

    @FXML
    private void handleShowAllEnrollments() {
        semestersTable.getSelectionModel().clearSelection();
        enrollmentSearchField.clear();
        applyEnrollmentFilter();
    }

    private void setupTables() {
        stuNameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        stuEmailCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        stuPhoneCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPhone()));
        stuDeptCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getDepartment())));
        stuGpaCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f", d.getValue().getGpa())));
        stuCreditsCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getCreditHours())));

        instNameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        instEmailCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        instPhoneCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPhone()));
        instTitleCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getTitle())));
        instDeptCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getDepartment())));
        instCoursesCol.setCellValueFactory(d -> new SimpleStringProperty(
                instructorCoursesMap.getOrDefault(d.getValue().getId(), "None")));

        adminNameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        adminEmailCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        adminPhoneCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPhone()));

        courseCodeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCode()));
        courseTitleCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitle()));
        courseCreditsCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getCreditHours())));
        courseDeadlineCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getWithdrawalDeadline() != null ? d.getValue().getWithdrawalDeadline().toString() : "-"));
        courseInstructorCol.setCellValueFactory(d -> {
            if (d.getValue().getInstructorId() == null) return new SimpleStringProperty("Unassigned");
            String id = d.getValue().getInstructorId().toString();
            return new SimpleStringProperty(instructorNames.getOrDefault(id, id));
        });

        semStudentCol.setCellValueFactory(d -> {
            String sid = d.getValue().getStudentId().toString();
            return new SimpleStringProperty(studentNames.getOrDefault(sid, sid));
        });
        semYearCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getYear())));
        semTermCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getSemester())));
        semGpaCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f", d.getValue().getGpa())));
        semCreditsCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getCreditHours())));

        enrStudentCol.setCellValueFactory(d -> {
            String sid = d.getValue().getStudentId().toString();
            return new SimpleStringProperty(studentNames.getOrDefault(sid, sid));
        });
        enrCourseCol.setCellValueFactory(d -> {
            String cid = d.getValue().getCourseId().toString();
            return new SimpleStringProperty(courseLabels.getOrDefault(cid, cid));
        });
        enrDateCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getRegistrationDate())));
        enrStatusCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getStatus())));
        enrGradeCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f", d.getValue().getStudentGrade())));
    }

    private void setupSelectionListeners() {
        studentsTable.getSelectionModel().selectedItemProperty().addListener((obs, o, s) -> {
            if (s != null) {
                stuNameField.setText(s.getName());
                stuEmailField.setText(s.getEmail());
                stuPhoneField.setText(s.getPhone());
                stuDeptBox.setValue(s.getDepartment());
            }
        });
        instructorsTable.getSelectionModel().selectedItemProperty().addListener((obs, o, i) -> {
            if (i != null) {
                instNameField.setText(i.getName());
                instEmailField.setText(i.getEmail());
                instPhoneField.setText(i.getPhone());
                instTitleBox.setValue(i.getTitle());
                instDeptBox.setValue(i.getDepartment());
            }
        });
        adminsTable.getSelectionModel().selectedItemProperty().addListener((obs, o, a) -> {
            if (a != null) {
                adminNameField.setText(a.getName());
                adminEmailField.setText(a.getEmail());
                adminPhoneField.setText(a.getPhone());
            }
        });
        coursesTable.getSelectionModel().selectedItemProperty().addListener((obs, o, c) -> {
            if (c != null) {
                courseCodeField.setText(c.getCode());
                courseTitleField.setText(c.getTitle());
                courseCreditsField.setText(String.valueOf(c.getCreditHours()));
                courseDeadlinePicker.setValue(c.getWithdrawalDeadline());
            }
        });
        semestersTable.getSelectionModel().selectedItemProperty().addListener((obs, o, sem) -> applyEnrollmentFilter());
    }

    private void refreshAll() {
        refreshInstructors();
        refreshStudents();
        refreshAdmins();
        refreshCourses();
        refreshSemesters();
        refreshEnrollments();
        refreshKpis();
    }

    private void refreshKpis() {
        try {
            List<Student> students = ControllerConfig.students.getAll();
            List<Course> courses = ControllerConfig.courses.getAll();
            List<Enrollment> atRisk = ControllerConfig.reports.getAtRisk(60.0);

            kpiStudentsLabel.setText(String.valueOf(students.size()));
            kpiCoursesLabel.setText(String.valueOf(courses.size()));
            kpiAtRiskLabel.setText(String.valueOf(atRisk.size()));
        } catch (Exception ignored) {
        }
    }

    // --- Students ---
    @FXML
    private void refreshStudents() {
        try {
            allStudents = ControllerConfig.students.getAll();
            studentNames.clear();
            for (Student s : allStudents) studentNames.put(s.getId(), s.getName());
            applyStudentFilter();
            refreshKpis();
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleSortStudentsByGpa() {
        loadStudentsWithOrder(new StudentOrderBy(true, false));
    }

    @FXML
    private void handleSortStudentsByName() {
        loadStudentsWithOrder(new StudentOrderBy(false, true));
    }

    private void loadStudentsWithOrder(StudentOrderBy orderBy) {
        try {
            String q = studentSearchField.getText();
            Department dept = studentFilterDeptBox.getValue();
            List<Student> list = ControllerConfig.students.getAll(new StudentFilter(dept, q, null), orderBy);
            studentsTable.setItems(FXCollections.observableArrayList(list));
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleResetStudents() {
        studentSearchField.clear();
        studentFilterDeptBox.setValue(null);
        refreshStudents();
    }

    @FXML
    private void handleAddStudent() {
        try {
            if (stuNameField.getText().isBlank() || stuEmailField.getText().isBlank()
                    || stuPassField.getText().isBlank() || stuDeptBox.getValue() == null) {
                AlertHelper.showError("Validation", "Name, email, password, and department are required.");
                return;
            }
            ControllerConfig.students.register(new CreateStudentRequest(
                    stuNameField.getText().trim(), stuEmailField.getText().trim(),
                    stuPassField.getText(), stuPhoneField.getText().trim(), stuDeptBox.getValue()));
            stuPassField.clear();
            refreshStudents();
            AlertHelper.showInfo("Success", "Student registered.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleUpdateStudent() {
        Student selected = studentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Selection", "Select a student first.");
            return;
        }
        try {
            ControllerConfig.students.update(selected.getId(),
                    new StudentUpdate(stuNameField.getText().trim(), stuPhoneField.getText().trim(), stuDeptBox.getValue()));
            refreshStudents();
            AlertHelper.showInfo("Success", "Student updated.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleDeleteStudent() {
        Student selected = studentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        if (!AlertHelper.confirm("Delete Student", "Delete " + selected.getName() + "?")) return;
        try {
            ControllerConfig.students.delete(selected.getId());
            refreshAll();
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleQuickOpenSemester() {
        Student selected = studentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Selection", "Select a student in the table first.");
            return;
        }
        ChoiceDialog<Semester> dialog = new ChoiceDialog<>(Semester.FALL, Semester.values());
        dialog.setTitle("Open Semester");
        dialog.setHeaderText("Open a new semester for " + selected.getName() + " (" + selected.getEmail() + ")");
        dialog.setContentText("Select Semester:");
        Optional<Semester> result = dialog.showAndWait();
        result.ifPresent(term -> {
            try {
                ControllerConfig.semesters.create(new CreateStudentSemesterRequest(selected.getId(), term));
                refreshSemesters();
                AlertHelper.showInfo("Success", term + " semester opened for " + selected.getName() + ".");
            } catch (Exception e) {
                AlertHelper.showError(e);
            }
        });
    }

    @FXML
    private void handleQuickEnrollStudent() {
        Student selected = studentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Selection", "Select a student in the table first.");
            return;
        }
        Dialog<Course> dialog = new Dialog<>();
        dialog.setTitle("Enroll Student in Course");
        dialog.setHeaderText("Enroll " + selected.getName() + " (" + selected.getEmail() + ")");
        ButtonType enrollBtnType = new ButtonType("Enroll", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(enrollBtnType, ButtonType.CANCEL);

        ComboBox<Course> coursePicker = new ComboBox<>();
        coursePicker.setPrefWidth(320);
        coursePicker.setPromptText("Type course code or title...");
        SearchableComboBox.bind(coursePicker, allCourses, c -> c.getCode() + " - " + c.getTitle());

        VBox content = new VBox(8, new Label("Search & select course:"), coursePicker);
        content.setStyle("-fx-padding: 10;");
        dialog.getDialogPane().setContent(content);
        dialog.setResultConverter(btn -> btn == enrollBtnType ? SearchableComboBox.getSelected(coursePicker) : null);

        Optional<Course> result = dialog.showAndWait();
        result.ifPresent(course -> {
            try {
                ControllerConfig.enrollments.register(selected.getId(), course.getId());
                refreshEnrollments();
                AlertHelper.showInfo("Success", selected.getName() + " enrolled in " + course.getCode() + ".");
            } catch (Exception e) {
                AlertHelper.showError(e);
            }
        });
    }

    @FXML
    private void handleViewSelectedTranscript() {
        Student selected = studentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Selection", "Select a student first.");
            return;
        }
        try {
            Transcript t = ControllerConfig.reports.getTranscript(selected.getId());
            StringBuilder sb = new StringBuilder();
            sb.append("Student: ").append(t.getStudentName()).append("\n");
            sb.append("ID: ").append(t.getStudentId()).append("\n");
            sb.append(String.format("Cumulative GPA: %.2f | Total Credits: %d%n%n", t.getGpa(), t.getTotalCreditHours()));
            if (t.getLines().isEmpty()) {
                sb.append("No completed courses yet.");
            } else {
                for (TranscriptLine line : t.getLines()) {
                    sb.append(String.format("%s (%d cr) — %.1f [%s]%n",
                            line.getCourseCode(), line.getCreditHours(), line.getStudentGrade(), line.getGrade()));
                }
            }
            AlertHelper.showInfo("Student Transcript", sb.toString());
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    // --- Instructors ---
    @FXML
    private void refreshInstructors() {
        try {
            allInstructors = ControllerConfig.instructors.getAll();
            instructorNames.clear();
            for (Instructor i : allInstructors) instructorNames.put(i.getId(), i.getName());
            applyInstructorFilter();
            SearchableComboBox.bind(assignInstructorBox, allInstructors, i -> i.getName() + " (" + i.getTitle() + ")");
            coursesTable.refresh();
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleAddInstructor() {
        try {
            if (instNameField.getText().isBlank() || instEmailField.getText().isBlank()
                    || instPassField.getText().isBlank() || instTitleBox.getValue() == null || instDeptBox.getValue() == null) {
                AlertHelper.showError("Validation", "All instructor fields are required.");
                return;
            }
            ControllerConfig.instructors.create(new CreateInstructorRequest(
                    instNameField.getText().trim(), instEmailField.getText().trim(),
                    instPassField.getText(), instPhoneField.getText().trim(),
                    instTitleBox.getValue(), instDeptBox.getValue()));
            instPassField.clear();
            refreshInstructors();
            AlertHelper.showInfo("Success", "Instructor added.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleUpdateInstructor() {
        Instructor selected = instructorsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Selection", "Select an instructor first.");
            return;
        }
        try {
            ControllerConfig.instructors.update(selected.getId(), new InstructorUpdate(
                    instNameField.getText().trim(), instPhoneField.getText().trim(),
                    instTitleBox.getValue(), instDeptBox.getValue()));
            refreshInstructors();
            AlertHelper.showInfo("Success", "Instructor updated.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleDeleteInstructor() {
        Instructor selected = instructorsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        if (!AlertHelper.confirm("Delete Instructor", "Delete " + selected.getName() + "?")) return;
        try {
            ControllerConfig.instructors.delete(selected.getId());
            refreshInstructors();
            refreshCourses();
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    // --- Administrators ---
    @FXML
    private void refreshAdmins() {
        try {
            adminsTable.setItems(FXCollections.observableArrayList(ControllerConfig.admins.getAll()));
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleAddAdmin() {
        try {
            if (adminNameField.getText().isBlank() || adminEmailField.getText().isBlank() || adminPassField.getText().isBlank()) {
                AlertHelper.showError("Validation", "Name, email, and password are required.");
                return;
            }
            ControllerConfig.admins.create(new CreateAdministratorRequest(
                    adminNameField.getText().trim(), adminEmailField.getText().trim(),
                    adminPassField.getText(), adminPhoneField.getText().trim()));
            adminPassField.clear();
            refreshAdmins();
            AlertHelper.showInfo("Success", "Administrator added.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleUpdateAdmin() {
        Administrator selected = adminsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Selection", "Select an administrator first.");
            return;
        }
        try {
            ControllerConfig.admins.update(selected.getId(),
                    new AdministratorUpdate(adminNameField.getText().trim(), adminPhoneField.getText().trim()));
            refreshAdmins();
            AlertHelper.showInfo("Success", "Administrator updated.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleDeleteAdmin() {
        Administrator selected = adminsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        User current = ControllerConfig.auth.getCurrentUser();
        if (current != null && selected.getId().equals(current.getId())) {
            AlertHelper.showError("Not Allowed", "You cannot delete the currently signed-in administrator account.");
            return;
        }
        if (!AlertHelper.confirm("Delete Admin", "Delete " + selected.getName() + "?")) return;
        try {
            ControllerConfig.admins.delete(selected.getId());
            refreshAdmins();
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    // --- Courses ---
    private void refreshCourses() {
        try {
            allCourses = ControllerConfig.courses.getAll();
            courseLabels.clear();
            instructorCoursesMap.clear();
            for (Course c : allCourses) {
                courseLabels.put(c.getId(), c.getCode() + " - " + c.getTitle());
                if (c.getInstructorId() != null) {
                    String iid = c.getInstructorId().toString();
                    instructorCoursesMap.merge(iid, c.getCode(), (a, b) -> a + ", " + b);
                }
            }
            applyCourseFilter();
            instructorsTable.refresh();
            refreshKpis();
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleAddCourse() {
        try {
            int credits = Integer.parseInt(courseCreditsField.getText().trim());
            LocalDate deadline = courseDeadlinePicker.getValue();
            ControllerConfig.courses.create(new CreateCourseRequest(
                    courseTitleField.getText().trim(), courseCodeField.getText().trim(), credits, deadline));
            refreshCourses();
            AlertHelper.showInfo("Success", "Course created.");
        } catch (NumberFormatException e) {
            AlertHelper.showError("Validation", "Credits must be an integer.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleUpdateCourse() {
        Course selected = coursesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Selection", "Select a course first.");
            return;
        }
        try {
            Integer credits = courseCreditsField.getText().isBlank() ? null : Integer.parseInt(courseCreditsField.getText().trim());
            ControllerConfig.courses.update(selected.getId(), new CourseUpdate(
                    courseTitleField.getText().trim(), courseCodeField.getText().trim(), credits, courseDeadlinePicker.getValue()));
            refreshCourses();
            AlertHelper.showInfo("Success", "Course updated.");
        } catch (NumberFormatException e) {
            AlertHelper.showError("Validation", "Credits must be an integer.");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleDeleteCourse() {
        Course selected = coursesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        if (!AlertHelper.confirm("Delete Course", "Delete " + selected.getCode() + "?")) return;
        try {
            ControllerConfig.courses.delete(selected.getId());
            refreshAll();
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleAssignInstructor() {
        Course course = coursesTable.getSelectionModel().getSelectedItem();
        Instructor inst = SearchableComboBox.getSelected(assignInstructorBox);
        if (course == null || inst == null) {
            AlertHelper.showError("Selection", "Select a course in the table and an instructor.");
            return;
        }
        try {
            ControllerConfig.courseAssignments.assign(inst.getId(), course.getId());
            refreshCourses();
            AlertHelper.showInfo("Success", "Assigned " + inst.getName() + " to " + course.getCode() + ".");
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleUnassignInstructor() {
        Course course = coursesTable.getSelectionModel().getSelectedItem();
        if (course == null) return;
        try {
            ControllerConfig.courseAssignments.unassign(course.getId());
            refreshCourses();
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    // --- Semesters & Enrollments ---
    private void refreshSemesters() {
        try {
            allSemesters = ControllerConfig.semesters.getAll();
            applySemesterFilter();
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleDeleteSemester() {
        StudentSemester selected = semestersTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        if (!AlertHelper.confirm("Delete Semester", "Delete this student semester?")) return;
        try {
            ControllerConfig.semesters.delete(selected.getId());
            refreshSemesters();
            refreshEnrollments();
            refreshStudents();
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    private void refreshEnrollments() {
        try {
            allEnrollments = ControllerConfig.enrollments.getAll();
            applyEnrollmentFilter();
            refreshKpis();
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleUpdateEnrollmentStatus() {
        Enrollment selected = enrollmentsTable.getSelectionModel().getSelectedItem();
        EnrollmentStatus status = enrStatusBox.getValue();
        if (selected == null || status == null) {
            AlertHelper.showError("Selection", "Select an enrollment and a status.");
            return;
        }
        try {
            ControllerConfig.enrollments.update(selected.getId(), new EnrollmentUpdate(status));
            refreshEnrollments();
            refreshStudents();
            refreshSemesters();
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleDeleteEnrollment() {
        Enrollment selected = enrollmentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        if (!AlertHelper.confirm("Delete Enrollment", "Delete this enrollment?")) return;
        try {
            ControllerConfig.enrollments.delete(selected.getId());
            refreshEnrollments();
            refreshStudents();
            refreshSemesters();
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
