package com.grading.ui.viewcontroller.admin;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class AdminDashboardController {

    @FXML private Label userNameLabel, userEmailLabel;
    @FXML private Label kpiStudentsLabel, kpiAvgGpaLabel, kpiCoursesLabel, kpiAtRiskLabel;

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
    @FXML private TableView<Instructor> instructorsTable;
    @FXML private TableColumn<Instructor, String> instNameCol, instEmailCol, instPhoneCol, instTitleCol, instDeptCol;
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
    @FXML private TableView<Course> coursesTable;
    @FXML private TableColumn<Course, String> courseCodeCol, courseTitleCol, courseCreditsCol, courseDeadlineCol, courseInstructorCol;
    @FXML private TextField courseCodeField, courseTitleField, courseCreditsField;
    @FXML private DatePicker courseDeadlinePicker;
    @FXML private ComboBox<Instructor> assignInstructorBox;

    // Semesters & Enrollments
    @FXML private ComboBox<Student> semStudentBox, enrStudentBox;
    @FXML private ComboBox<Semester> semTermBox;
    @FXML private TableView<StudentSemester> semestersTable;
    @FXML private TableColumn<StudentSemester, String> semStudentCol, semYearCol, semTermCol, semGpaCol, semCreditsCol;
    @FXML private ComboBox<Course> enrCourseBox;
    @FXML private ComboBox<EnrollmentStatus> enrStatusBox;
    @FXML private TableView<Enrollment> enrollmentsTable;
    @FXML private TableColumn<Enrollment, String> enrStudentCol, enrCourseCol, enrDateCol, enrStatusCol, enrGradeCol;

    private final Map<String, String> studentNames = new HashMap<>();
    private final Map<String, String> instructorNames = new HashMap<>();
    private final Map<String, String> courseLabels = new HashMap<>();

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
        semTermBox.setItems(FXCollections.observableArrayList(Semester.values()));
        enrStatusBox.setItems(FXCollections.observableArrayList(EnrollmentStatus.values()));

        StringConverter<Student> studentConverter = new StringConverter<>() {
            @Override public String toString(Student s) { return s == null ? "" : s.getName() + " (" + s.getEmail() + ")"; }
            @Override public Student fromString(String s) { return null; }
        };
        semStudentBox.setConverter(studentConverter);
        enrStudentBox.setConverter(studentConverter);

        assignInstructorBox.setConverter(new StringConverter<>() {
            @Override public String toString(Instructor i) { return i == null ? "" : i.getName() + " (" + i.getTitle() + ")"; }
            @Override public Instructor fromString(String s) { return null; }
        });

        enrCourseBox.setConverter(new StringConverter<>() {
            @Override public String toString(Course c) { return c == null ? "" : c.getCode() + " - " + c.getTitle(); }
            @Override public Course fromString(String s) { return null; }
        });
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
            double avgGpa = students.isEmpty() ? 0.0
                    : students.stream().mapToDouble(Student::getGpa).average().orElse(0.0);
            kpiAvgGpaLabel.setText(String.format("%.2f", avgGpa));
            kpiCoursesLabel.setText(String.valueOf(courses.size()));
            kpiAtRiskLabel.setText(String.valueOf(atRisk.size()));
        } catch (Exception ignored) {
        }
    }

    // --- Students ---
    @FXML
    private void refreshStudents() {
        try {
            List<Student> list = ControllerConfig.students.getAll();
            studentNames.clear();
            for (Student s : list) studentNames.put(s.getId(), s.getName());
            studentsTable.setItems(FXCollections.observableArrayList(list));
            semStudentBox.setItems(FXCollections.observableArrayList(list));
            enrStudentBox.setItems(FXCollections.observableArrayList(list));
            refreshKpis();
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleSearchStudents() {
        loadStudentsWithOrder(new StudentOrderBy(false, false));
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
            List<Instructor> list = ControllerConfig.instructors.getAll();
            instructorNames.clear();
            for (Instructor i : list) instructorNames.put(i.getId(), i.getName());
            instructorsTable.setItems(FXCollections.observableArrayList(list));
            assignInstructorBox.setItems(FXCollections.observableArrayList(list));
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
            List<Course> list = ControllerConfig.courses.getAll();
            courseLabels.clear();
            for (Course c : list) courseLabels.put(c.getId(), c.getCode() + " - " + c.getTitle());
            coursesTable.setItems(FXCollections.observableArrayList(list));
            enrCourseBox.setItems(FXCollections.observableArrayList(list));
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
            refreshCourses();
            refreshEnrollments();
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleAssignInstructor() {
        Course course = coursesTable.getSelectionModel().getSelectedItem();
        Instructor inst = assignInstructorBox.getValue();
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
            semestersTable.setItems(FXCollections.observableArrayList(ControllerConfig.semesters.getAll()));
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleCreateSemester() {
        Student s = semStudentBox.getValue();
        Semester term = semTermBox.getValue();
        if (s == null || term == null) {
            AlertHelper.showError("Validation", "Select a student and semester.");
            return;
        }
        try {
            ControllerConfig.semesters.create(new CreateStudentSemesterRequest(s.getId(), term));
            refreshSemesters();
            AlertHelper.showInfo("Success", "Semester opened for " + s.getName() + ".");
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
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    private void refreshEnrollments() {
        try {
            enrollmentsTable.setItems(FXCollections.observableArrayList(ControllerConfig.enrollments.getAll()));
            refreshKpis();
        } catch (Exception e) {
            AlertHelper.showError(e);
        }
    }

    @FXML
    private void handleRegisterEnrollment() {
        Student s = enrStudentBox.getValue();
        Course c = enrCourseBox.getValue();
        if (s == null || c == null) {
            AlertHelper.showError("Validation", "Select both a student and a course.");
            return;
        }
        try {
            ControllerConfig.enrollments.register(s.getId(), c.getId());
            refreshEnrollments();
            AlertHelper.showInfo("Success", "Student enrolled.");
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
