package com.grading;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.grading.config.ControllerConfig;
import com.grading.config.Seeder;
import com.grading.dto.Assessment.CreateAssessmentRequest;
import com.grading.dto.Course.CreateCourseRequest;
import com.grading.dto.Enrollment.EnrollmentFilter;
import com.grading.dto.Enrollment.EnrollmentUpdate;
import com.grading.dto.Mark.CreateMarkRequest;
import com.grading.dto.Student.CreateStudentRequest;
import com.grading.dto.courseStatistics.CourseStatistics;
import com.grading.dto.transcript.Transcript;
import com.grading.dto.transcriptLine.TranscriptLine;
import com.grading.exceptions.InvalidCredentialsException;
import com.grading.models.Assessment;
import com.grading.models.Course;
import com.grading.models.Enrollment;
import com.grading.models.Instructor;
import com.grading.models.Student;
import com.grading.models.User;
import com.grading.models.enums.Department;
import com.grading.models.enums.EnrollmentStatus;
import com.grading.repo.ICsvSerializable;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Entry point. main() seeds the data, then runs the console: login first, then a menu
 * with the controllers the logged-in role may use. Every action goes through ControllerConfig,
 * so the authorization checks inside the controllers still apply.
 * The JavaFX methods below are kept for the GUI and are not started from main() for now.
 */
public class Main extends Application {

    private static Scene scene;
    private static final Scanner in = new Scanner(System.in);

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("primary"), 640, 480);
        stage.setScene(scene);
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        Seeder.seed();
        System.out.println("=== Student Grading System ===");

        while (true) {
            User user = login();
            if (user == null) {
                System.out.println("Goodbye.");
                // JavaFX keeps a thread alive once loaded, so end the program explicitly
                System.exit(0);
            }
            System.out.println("\nWelcome, " + user.getName() + " (" + user.getRole() + ")");

            switch (user.getRole()) {
                case STUDENT -> studentMenu();
                case INSTRUCTOR -> instructorMenu();
                case ADMINISTRATOR -> adminMenu();
            }

            ControllerConfig.auth.logout();
            System.out.println("Logged out.\n");
        }
    }

    // ---------- authentication ----------

    // returns the logged-in user, or null when the user types "exit"
    private static User login() {
        while (true) {
            System.out.println("\nLogin (type exit as the email to quit)");
            String email = readLine("Email: ");
            if (email.equalsIgnoreCase("exit")) {
                return null;
            }
            String password = readLine("Password: ");
            try {
                ControllerConfig.auth.authenticate(email, password);
                return ControllerConfig.auth.getCurrentUser();
            } catch (InvalidCredentialsException e) {
                System.out.println("Wrong email or password, try again.");
            } catch (RuntimeException e) {
                System.out.println("Login failed: " + e.getMessage());
            }
        }
    }

    // ---------- student ----------

    private static void studentMenu() {
        while (true) {
            int choice = menu("Student menu",
                    "My profile and GPA",
                    "All courses",
                    "My enrollments",
                    "Register for a course",
                    "Withdraw from a course",
                    "My transcript");
            if (choice == 0) {
                return;
            }
            run(() -> {
                switch (choice) {
                    case 1 -> {
                        Student me = (Student) ControllerConfig.auth.getCurrentUser();
                        // StudentController has no getMyProfile(), so the current GPA comes from the transcript
                        Transcript transcript = ControllerConfig.students.getMyTranscript();
                        System.out.println(me.getName() + " | " + me.getEmail() + " | " + me.getDepartment()
                                + " | GPA " + transcript.getGpa() + " | earned hours " + transcript.getTotalCreditHours());
                    }
                    case 2 -> printCourses(ControllerConfig.courses.getAll());
                    case 3 -> printEnrollments(ControllerConfig.students.getMyEnrollments(), false);
                    case 4 -> {
                        Course course = pick("Course", ControllerConfig.courses.getAll(), Main::courseText);
                        if (course != null) {
                            ControllerConfig.students.registerForCourse(course.getId());
                            System.out.println("Registered in " + course.getCode() + ".");
                        }
                    }
                    case 5 -> {
                        List<Enrollment> active = ControllerConfig.students.getMyEnrollments().stream()
                                .filter(e -> e.getStatus() == EnrollmentStatus.ACTIVE).toList();
                        Enrollment enrollment = pick("Enrollment", active, e -> courseCode(e.getCourseId().toString()));
                        if (enrollment != null) {
                            // the controller passes this id straight to withdraw(enrollmentId)
                            ControllerConfig.students.withdrawFromCourse(enrollment.getId());
                            System.out.println("Withdrawn.");
                        }
                    }
                    case 6 -> printTranscript(ControllerConfig.students.getMyTranscript());
                }
            });
        }
    }

    // ---------- instructor ----------

    private static void instructorMenu() {
        while (true) {
            int choice = menu("Instructor menu",
                    "My profile",
                    "My courses",
                    "Students in my course",
                    "Assessments of my course",
                    "Add an exam, assignment or project",
                    "Enter a mark",
                    "Course statistics",
                    "Top students in my course",
                    "At-risk students in my course");
            if (choice == 0) {
                return;
            }
            run(() -> {
                switch (choice) {
                    case 1 -> {
                        Instructor me = ControllerConfig.instructors.getMyProfile();
                        System.out.println(me.getName() + " | " + me.getEmail() + " | " + me.getTitle() + " | " + me.getDepartment());
                    }
                    case 2 -> printCourses(ControllerConfig.instructors.getMyCourses());
                    case 3 -> {
                        Course course = pickMyCourse();
                        if (course != null) {
                            for (Student s : ControllerConfig.instructors.getStudentsInMyCourse(course.getId())) {
                                System.out.println("  " + s.getName() + " | " + s.getEmail());
                            }
                        }
                    }
                    case 4 -> {
                        Course course = pickMyCourse();
                        if (course != null) {
                            for (Assessment a : assessmentsOf(course)) {
                                System.out.println("  " + a.getType() + " | " + a.getTitle() + " | out of " + a.getMaxGrade());
                            }
                        }
                    }
                    case 5 -> {
                        Course course = pickMyCourse();
                        if (course == null) {
                            return;
                        }
                        int type = menu("Type", "Exam", "Assignment", "Project");
                        if (type == 0) {
                            return;
                        }
                        CreateAssessmentRequest request = new CreateAssessmentRequest(
                                course.getId(), readLine("Title: "), readInt("Max grade: "));
                        switch (type) {
                            case 1 -> ControllerConfig.exams.create(request);
                            case 2 -> ControllerConfig.assignments.create(request);
                            case 3 -> ControllerConfig.projects.create(request);
                        }
                        System.out.println("Added.");
                    }
                    case 6 -> {
                        Course course = pickMyCourse();
                        if (course == null) {
                            return;
                        }
                        List<Enrollment> enrollments = ControllerConfig.enrollments.getAll(
                                new EnrollmentFilter(null, course.getId(), null, null), null);
                        Enrollment enrollment = pick("Student", enrollments,
                                e -> studentName(e) + " | " + e.getStatus());
                        if (enrollment == null) {
                            return;
                        }
                        Assessment assessment = pick("Assessment", assessmentsOf(course),
                                a -> a.getType() + " | " + a.getTitle() + " | out of " + a.getMaxGrade());
                        if (assessment == null) {
                            return;
                        }
                        double grade = readDouble("Grade: ");
                        ControllerConfig.marks.create(new CreateMarkRequest(enrollment.getId(),
                                ((ICsvSerializable) assessment).getId(), assessment.getType(), grade));
                        System.out.println("Mark saved.");
                    }
                    case 7 -> {
                        Course course = pickMyCourse();
                        if (course != null) {
                            printStatistics(ControllerConfig.reports.getCourseStatistics(course.getId()));
                        }
                    }
                    case 8 -> {
                        Course course = pickMyCourse();
                        if (course != null) {
                            int n = readInt("How many: ");
                            printEnrollments(ControllerConfig.reports.getTopStudents(course.getId(), n), true);
                        }
                    }
                    case 9 -> {
                        Course course = pickMyCourse();
                        if (course != null) {
                            double threshold = readDouble("Threshold (e.g. 50): ");
                            printEnrollments(ControllerConfig.reports.getAtRisk(course.getId(), threshold), true);
                        }
                    }
                }
            });
        }
    }

    // ---------- administrator ----------

    private static void adminMenu() {
        while (true) {
            int choice = menu("Administrator menu",
                    "All courses",
                    "Add a course",
                    "Assign an instructor to a course",
                    "All students",
                    "All instructors",
                    "Add a student",
                    "Mark a course as completed for its students",
                    "Top students (all courses)",
                    "At-risk students (all courses)",
                    "Student transcript");
            if (choice == 0) {
                return;
            }
            run(() -> {
                switch (choice) {
                    case 1 -> printCourses(ControllerConfig.courses.getAll());
                    case 2 -> {
                        Course course = ControllerConfig.courses.create(new CreateCourseRequest(
                                readLine("Title: "), readLine("Code: "), readInt("Credit hours: "),
                                LocalDate.now().plusDays(readInt("Withdrawal deadline in days from today: "))));
                        System.out.println("Added " + course.getCode() + ".");
                    }
                    case 3 -> {
                        Course course = pick("Course", ControllerConfig.courses.getAll(), Main::courseText);
                        if (course == null) {
                            return;
                        }
                        Instructor instructor = pick("Instructor", ControllerConfig.instructors.getAll(),
                                i -> i.getName() + " | " + i.getEmail());
                        if (instructor != null) {
                            ControllerConfig.courseAssignments.assign(instructor.getId(), course.getId());
                            System.out.println(instructor.getName() + " now teaches " + course.getCode() + ".");
                        }
                    }
                    case 4 -> {
                        for (Student s : ControllerConfig.students.getAll()) {
                            System.out.println("  " + s.getName() + " | " + s.getEmail() + " | GPA " + s.getGpa());
                        }
                    }
                    case 5 -> {
                        for (Instructor i : ControllerConfig.instructors.getAll()) {
                            System.out.println("  " + i.getName() + " | " + i.getEmail() + " | " + i.getTitle());
                        }
                    }
                    case 6 -> {
                        Department department = pick("Department", List.of(Department.values()), Department::name);
                        if (department == null) {
                            return;
                        }
                        Student student = ControllerConfig.students.register(new CreateStudentRequest(
                                readLine("Name: "), readLine("Email: "), readLine("Password: "),
                                readLine("Phone: "), department));
                        System.out.println("Added " + student.getName() + ".");
                    }
                    case 7 -> {
                        Course course = pick("Course", ControllerConfig.courses.getAll(), Main::courseText);
                        if (course == null) {
                            return;
                        }
                        List<Enrollment> active = ControllerConfig.enrollments.getAll(
                                new EnrollmentFilter(null, course.getId(), null, EnrollmentStatus.ACTIVE), null);
                        for (Enrollment e : active) {
                            ControllerConfig.enrollments.update(e.getId(), new EnrollmentUpdate(EnrollmentStatus.COMPLETED));
                        }
                        System.out.println(active.size() + " enrollment(s) completed, GPAs updated.");
                    }
                    case 8 -> {
                        int n = readInt("How many: ");
                        for (Student s : ControllerConfig.reports.getTopStudents(n)) {
                            System.out.println("  " + s.getName() + " | GPA " + s.getGpa());
                        }
                    }
                    case 9 -> {
                        double threshold = readDouble("Threshold (e.g. 50): ");
                        printEnrollments(ControllerConfig.reports.getAtRisk(threshold), true);
                    }
                    case 10 -> {
                        Student student = pick("Student", ControllerConfig.students.getAll(),
                                s -> s.getName() + " | " + s.getEmail());
                        if (student != null) {
                            printTranscript(ControllerConfig.reports.getTranscript(student.getId()));
                        }
                    }
                }
            });
        }
    }

    // ---------- helpers ----------

    // runs one action and prints a clear message instead of crashing
    private static void run(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static int menu(String title, String... options) {
        System.out.println("\n--- " + title + " ---");
        for (int i = 0; i < options.length; i++) {
            System.out.println((i + 1) + ". " + options[i]);
        }
        System.out.println("0. Back / Logout");
        while (true) {
            int choice = readInt("Choose: ");
            if (choice >= 0 && choice <= options.length) {
                return choice;
            }
            System.out.println("Choose a number between 0 and " + options.length + ".");
        }
    }

    // shows a numbered list and returns the chosen item, or null for 0
    private static <T> T pick(String label, List<T> items, java.util.function.Function<T, String> text) {
        if (items.isEmpty()) {
            System.out.println("Nothing to choose from.");
            return null;
        }
        System.out.println(label + ":");
        for (int i = 0; i < items.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + text.apply(items.get(i)));
        }
        while (true) {
            int choice = readInt("Choose (0 to cancel): ");
            if (choice == 0) {
                return null;
            }
            if (choice >= 1 && choice <= items.size()) {
                return items.get(choice - 1);
            }
            System.out.println("Choose a number between 0 and " + items.size() + ".");
        }
    }

    private static Course pickMyCourse() {
        return pick("Course", ControllerConfig.instructors.getMyCourses(), Main::courseText);
    }

    private static List<Assessment> assessmentsOf(Course course) {
        List<Assessment> all = new ArrayList<>();
        all.addAll(ControllerConfig.exams.getAll(course.getId()));
        all.addAll(ControllerConfig.assignments.getAll(course.getId()));
        all.addAll(ControllerConfig.projects.getAll(course.getId()));
        return all;
    }

    // the enrollment loads its own student, so no extra controller call is needed
    private static String studentName(Enrollment e) {
        e.loadRelations();
        return e.getStudent() == null ? e.getStudentId().toString() : e.getStudent().getName();
    }

    private static String courseText(Course c) {
        return c.getCode() + " | " + c.getTitle() + " | " + c.getCreditHours() + " hours";
    }

    private static String courseCode(String courseId) {
        try {
            return ControllerConfig.courses.getById(courseId).getCode();
        } catch (RuntimeException e) {
            return courseId;
        }
    }

    private static void printCourses(List<Course> courses) {
        if (courses.isEmpty()) {
            System.out.println("No courses.");
        }
        for (Course c : courses) {
            System.out.println("  " + courseText(c));
        }
    }

    // withStudent: also show the student's name (not needed in the student's own list)
    private static void printEnrollments(List<Enrollment> enrollments, boolean withStudent) {
        if (enrollments.isEmpty()) {
            System.out.println("Nothing found.");
        }
        for (Enrollment e : enrollments) {
            String who = withStudent ? studentName(e) + " | " : "";
            System.out.println("  " + who + courseCode(e.getCourseId().toString()) + " | " + e.getStatus()
                    + " | grade " + e.getStudentGrade());
        }
    }

    private static void printTranscript(Transcript t) {
        System.out.println("Transcript of " + t.getStudentName());
        for (TranscriptLine line : t.getLines()) {
            System.out.println("  " + line.getCourseCode() + " | " + line.getCreditHours() + " hours | "
                    + line.getStudentGrade() + " | " + line.getGrade());
        }
        System.out.println("GPA " + t.getGpa() + " | earned hours " + t.getTotalCreditHours());
    }

    private static void printStatistics(CourseStatistics s) {
        System.out.printf("Students %d | average %.1f | highest %.1f | lowest %.1f | pass rate %.0f%%%n",
                s.getStudentCount(), s.getAverage(), s.getHighest(), s.getLowest(), s.getPassRate());
        s.getDistribution().forEach((grade, count) -> {
            if (count > 0) {
                System.out.println("  " + grade + " " + "*".repeat(count));
            }
        });
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {
            System.exit(0);
        }
        return in.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}
