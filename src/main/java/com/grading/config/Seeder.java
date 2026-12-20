package com.grading.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import org.mindrot.jbcrypt.BCrypt;

import com.grading.fileHandler.CsvFileHandler;
import com.grading.models.Administrator;
import com.grading.models.Assignment;
import com.grading.models.Course;
import com.grading.models.Enrollment;
import com.grading.models.Exam;
import com.grading.models.Instructor;
import com.grading.models.Mark;
import com.grading.models.Project;
import com.grading.models.Student;
import com.grading.models.StudentSemester;
import com.grading.models.enums.AssessmentType;
import com.grading.models.enums.Department;
import com.grading.models.enums.EnrollmentStatus;
import com.grading.models.enums.Grade;
import com.grading.models.enums.Semester;
import com.grading.models.enums.Title;

// Fast bulk seeder: generates 3 admins, 50 instructors, 50 courses (150 assessments),
// and 2000 students (6000 enrollments, 18000 marks) in ~1 second using batch CSV writes.
public class Seeder {

    public static final String ADMIN_EMAIL = "admin@dava.edu";
    public static final String ADMIN_PASSWORD = "admin123";
    public static final String INSTRUCTOR_EMAIL = "instructor1@dava.edu";
    public static final String INSTRUCTOR_PASSWORD = "instructor123";
    public static final String STUDENT_EMAIL = "student1@dava.edu";
    public static final String STUDENT_PASSWORD = "student123";

    private static final int ADMIN_COUNT = 3;
    private static final int INSTRUCTOR_COUNT = 50;
    private static final int COURSE_COUNT = 50;
    private static final int STUDENT_COUNT = 2000;

    private static final int EXAM_MAX = 50;
    private static final int ASSIGNMENT_MAX = 20;
    private static final int PROJECT_MAX = 30;

    private static final String[] FIRST_NAMES = {
            "Ahmed", "Mohamed", "Omar", "Youssef", "Belal", "Karim", "Tarek", "Mostafa", "Khaled", "Hassan",
            "Ali", "Ibrahim", "Mahmoud", "Ziad", "Seif", "Nour", "Sara", "Mariam", "Salma", "Hana",
            "Nada", "Yara", "Farah", "Laila", "Amina", "Rana", "Dina", "Hager", "Malak", "Jana"
    };

    private static final String[] LAST_NAMES = {
            "Hassan", "Ibrahim", "Mahmoud", "Mansour", "El-Sayed", "Farouk", "Nabil", "Fathy", "Samir", "Adel",
            "Kamel", "Saeed", "Gamal", "Rashad", "Sherif", "Hamed", "Zaki", "Mourad", "Tawfik", "Yassin",
            "Salem", "Aziz", "Helmy", "Shawky", "Ezzat", "Badr", "Refaat", "Lotfy", "Gad", "Othman"
    };

    private static final String[] COURSE_PREFIXES = {
            "CS", "EE", "ME", "CE", "BM", "CH", "AE", "MA", "PH", "AR"
    };

    private static final String[] COURSE_TOPICS = {
            "Object-Oriented Programming", "Data Structures", "Algorithms", "Database Systems", "Operating Systems",
            "Computer Networks", "Software Engineering", "Digital Logic", "Signals & Systems", "Control Engineering",
            "Thermodynamics", "Fluid Mechanics", "Biomedical Instrumentation", "Medical Imaging", "Machine Learning",
            "Artificial Intelligence", "Embedded Systems", "Microprocessors", "Linear Algebra", "Differential Equations",
            "Probability & Statistics", "Circuit Analysis", "Electronics", "Power Systems", "Structural Analysis"
    };

    public static void seed() {
        if (!UseCaseConfig.admins.getAll().isEmpty()) {
            return;
        }

        try {
            Files.createDirectories(Path.of("data"));
        } catch (Exception ignored) {
        }

        Random rand = new Random(42);
        CsvFileHandler csv = new CsvFileHandler();
        Department[] departments = Department.values();
        Title[] titles = Title.values();

        // Hash each demo password once (instead of 2053 separate BCrypt calls)
        String adminHash = BCrypt.hashpw(ADMIN_PASSWORD, BCrypt.gensalt(10));
        String instructorHash = BCrypt.hashpw(INSTRUCTOR_PASSWORD, BCrypt.gensalt(10));
        String studentHash = BCrypt.hashpw(STUDENT_PASSWORD, BCrypt.gensalt(10));

        // 1. Administrators (3)
        List<String[]> adminRows = new ArrayList<>();
        for (int i = 1; i <= ADMIN_COUNT; i++) {
            String email = (i == 1) ? ADMIN_EMAIL : "admin" + i + "@dava.edu";
            String name = (i == 1) ? "System Admin" : "Admin " + FIRST_NAMES[i % FIRST_NAMES.length];
            Administrator admin = new Administrator(name, email, adminHash, String.format("010000000%02d", i));
            adminRows.add(admin.toCsvRow());
        }
        csv.writeAll("data/administrators.csv", new Administrator().getHeaders(), adminRows);

        // 2. Instructors (50)
        List<Instructor> instructors = new ArrayList<>();
        List<String[]> instructorRows = new ArrayList<>();
        for (int i = 1; i <= INSTRUCTOR_COUNT; i++) {
            String name = "Dr. " + FIRST_NAMES[rand.nextInt(FIRST_NAMES.length)] + " "
                    + LAST_NAMES[rand.nextInt(LAST_NAMES.length)];
            String email = "instructor" + i + "@dava.edu";
            String phone = String.format("011%08d", 10000000 + i);
            Title title = titles[i % titles.length];
            Department dept = departments[i % departments.length];
            Instructor inst = new Instructor(name, email, instructorHash, phone, title, dept);
            instructors.add(inst);
            instructorRows.add(inst.toCsvRow());
        }
        csv.writeAll("data/instructors.csv", new Instructor().getHeaders(), instructorRows);

        // 3. Courses (50) + Assessments (50 exams, 50 assignments, 50 projects)
        List<Course> courses = new ArrayList<>();
        List<String[]> courseRows = new ArrayList<>();
        List<Exam> exams = new ArrayList<>();
        List<Assignment> assignments = new ArrayList<>();
        List<Project> projects = new ArrayList<>();
        List<String[]> examRows = new ArrayList<>();
        List<String[]> assignmentRows = new ArrayList<>();
        List<String[]> projectRows = new ArrayList<>();

        LocalDate today = LocalDate.now();
        for (int i = 0; i < COURSE_COUNT; i++) {
            String prefix = COURSE_PREFIXES[i % COURSE_PREFIXES.length];
            String code = prefix + (101 + i);
            String title = COURSE_TOPICS[i % COURSE_TOPICS.length] + (i >= COURSE_TOPICS.length ? " II" : "");
            int credits = (i % 3 == 0) ? 4 : 3;
            LocalDate deadline = today.plusDays(15 + (i % 45));
            Course course = new Course(title, code, credits, deadline);
            course.setInstructorId(UUID.fromString(instructors.get(i).getId()));
            courses.add(course);
            courseRows.add(course.toCsvRow());

            UUID cid = UUID.fromString(course.getId());
            Exam exam = new Exam(cid, code + " Final Exam", EXAM_MAX);
            Assignment assignment = new Assignment(cid, code + " Assignment 1", ASSIGNMENT_MAX);
            Project project = new Project(cid, code + " Course Project", PROJECT_MAX);

            exams.add(exam);
            assignments.add(assignment);
            projects.add(project);
            examRows.add(exam.toCsvRow());
            assignmentRows.add(assignment.toCsvRow());
            projectRows.add(project.toCsvRow());
        }
        csv.writeAll("data/courses.csv", new Course().getHeaders(), courseRows);
        csv.writeAll("data/exams.csv", new Exam().getHeaders(), examRows);
        csv.writeAll("data/assignments.csv", new Assignment().getHeaders(), assignmentRows);
        csv.writeAll("data/projects.csv", new Project().getHeaders(), projectRows);

        // 4. Students (2000), Semesters (2000), Enrollments (6000), Marks (18000)
        List<String[]> studentRows = new ArrayList<>(STUDENT_COUNT);
        List<String[]> semesterRows = new ArrayList<>(STUDENT_COUNT);
        List<String[]> enrollmentRows = new ArrayList<>(STUDENT_COUNT * 3);
        List<String[]> markRows = new ArrayList<>(STUDENT_COUNT * 9);

        int year = today.getYear();
        Semester currentTerm = currentSemester(today);

        for (int i = 1; i <= STUDENT_COUNT; i++) {
            String name = FIRST_NAMES[rand.nextInt(FIRST_NAMES.length)] + " "
                    + LAST_NAMES[rand.nextInt(LAST_NAMES.length)];
            String email = "student" + i + "@dava.edu";
            String phone = String.format("012%08d", 10000000 + i);
            Department dept = departments[rand.nextInt(departments.length)];

            Student student = new Student(name, email, studentHash, phone, dept);
            UUID studentUuid = UUID.fromString(student.getId());

            StudentSemester sem = new StudentSemester(studentUuid, year, currentTerm);
            UUID semUuid = UUID.fromString(sem.getId());

            // Base performance around 0.42 to 0.99 (normal-ish spread with ~10% at-risk)
            double basePerf = Math.max(0.35, Math.min(0.99, 0.78 + rand.nextGaussian() * 0.14));

            // Pick 3 distinct courses for this student (student1 always gets courses 0, 7, 14)
            int startCourse = (i == 1) ? 0 : rand.nextInt(COURSE_COUNT);
            double totalPoints = 0;
            int attemptedHours = 0;
            int earnedHours = 0;

            for (int k = 0; k < 3; k++) {
                int cIdx = (startCourse + k * 7) % COURSE_COUNT;
                Course course = courses.get(cIdx);
                UUID courseUuid = UUID.fromString(course.getId());

                Enrollment enrollment = new Enrollment(studentUuid, courseUuid, semUuid);
                UUID enrUuid = UUID.fromString(enrollment.getId());

                double perf = Math.max(0.25, Math.min(1.0, basePerf + (rand.nextDouble() - 0.5) * 0.12));
                double examScore = Math.round(EXAM_MAX * perf * 2) / 2.0;
                double assScore = Math.round(ASSIGNMENT_MAX * perf * 2) / 2.0;
                double projScore = Math.round(PROJECT_MAX * perf * 2) / 2.0;

                Mark mExam = new Mark(enrUuid, UUID.fromString(exams.get(cIdx).getId()), AssessmentType.EXAM, examScore);
                Mark mAss = new Mark(enrUuid, UUID.fromString(assignments.get(cIdx).getId()), AssessmentType.ASSIGNMENT, assScore);
                Mark mProj = new Mark(enrUuid, UUID.fromString(projects.get(cIdx).getId()), AssessmentType.PROJECT, projScore);

                ArrayList<Mark> enrMarks = new ArrayList<>(3);
                enrMarks.add(mExam);
                enrMarks.add(mAss);
                enrMarks.add(mProj);
                enrollment.calculateStudentGrade(enrMarks);

                // First 2 courses are COMPLETED (count in GPA/Transcript), 3rd is ACTIVE (can withdraw)
                if (k < 2) {
                    enrollment.setStatus(EnrollmentStatus.COMPLETED);
                    Grade g = ServiceConfig.gpa.toGrade(enrollment.getStudentGrade());
                    int hours = course.getCreditHours();
                    totalPoints += g.getGrade() * hours;
                    attemptedHours += hours;
                    if (g != Grade.F) {
                        earnedHours += hours;
                    }
                } else {
                    enrollment.setStatus(EnrollmentStatus.ACTIVE);
                }

                markRows.add(mExam.toCsvRow());
                markRows.add(mAss.toCsvRow());
                markRows.add(mProj.toCsvRow());
                enrollmentRows.add(enrollment.toCsvRow());
            }

            double gpa = attemptedHours == 0 ? 0.0 : Math.round(totalPoints / attemptedHours * 100) / 100.0;
            sem.setGpa(gpa);
            sem.setCreditHours(earnedHours);
            student.setGpa(gpa);
            student.setCreditHours(earnedHours);

            semesterRows.add(sem.toCsvRow());
            studentRows.add(student.toCsvRow());
        }

        csv.writeAll("data/students.csv", new Student().getHeaders(), studentRows);
        csv.writeAll("data/student_semesters.csv", new StudentSemester().getHeaders(), semesterRows);
        csv.writeAll("data/enrollments.csv", new Enrollment().getHeaders(), enrollmentRows);
        csv.writeAll("data/marks.csv", new Mark().getHeaders(), markRows);
    }

    private static Semester currentSemester(LocalDate date) {
        int month = date.getMonthValue();
        if (month >= 2 && month <= 6) {
            return Semester.SPRING;
        }
        if (month == 7 || month == 8) {
            return Semester.SUMMER;
        }
        return Semester.FALL;
    }
}
