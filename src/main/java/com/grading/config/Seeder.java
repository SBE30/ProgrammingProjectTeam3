package com.grading.config;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.grading.dto.Administrator.CreateAdministratorRequest;
import com.grading.dto.Assessment.CreateAssessmentRequest;
import com.grading.dto.Course.CreateCourseRequest;
import com.grading.dto.Enrollment.CreateEnrollmentRequest;
import com.grading.dto.Enrollment.EnrollmentUpdate;
import com.grading.dto.Instructor.CreateInstructorRequest;
import com.grading.dto.Mark.CreateMarkRequest;
import com.grading.dto.Student.CreateStudentRequest;
import com.grading.dto.StudentSemester.CreateStudentSemesterRequest;
import com.grading.models.Assessment;
import com.grading.models.Course;
import com.grading.models.Enrollment;
import com.grading.models.Instructor;
import com.grading.models.Student;
import com.grading.models.enums.Department;
import com.grading.models.enums.EnrollmentStatus;
import com.grading.models.enums.Semester;
import com.grading.models.enums.Title;
import com.grading.repo.ICsvSerializable;

// Fills the CSV files with sample data on the first run, through the use cases.
// Runs only when there are no administrators yet, so the data is never duplicated.
public class Seeder {

    public static final String ADMIN_PASSWORD = "admin123";
    public static final String INSTRUCTOR_PASSWORD = "instructor123";
    public static final String STUDENT_PASSWORD = "student123";

    // each course: exam 50 + assignment 20 + project 30 = 100
    private static final int EXAM_MAX = 50;
    private static final int ASSIGNMENT_MAX = 20;
    private static final int PROJECT_MAX = 30;

    // how well each student does (fraction of the full mark); student 9 is at risk
    private static final double[] PERFORMANCE = {0.98, 0.93, 0.88, 0.83, 0.79, 0.74, 0.69, 0.63, 0.45, 0.90};

    public static void seed() {
        if (!UseCaseConfig.admins.getAll().isEmpty()) {
            return;
        }

        UseCaseConfig.admins.create(new CreateAdministratorRequest(
                "System Admin", "admin@grading.com", ADMIN_PASSWORD, "01000000000"));

        List<Instructor> instructors = createInstructors();
        List<Course> courses = createCourses();
        List<Student> students = createStudents();

        // one instructor per course
        for (int i = 0; i < courses.size(); i++) {
            UseCaseConfig.assignInstructor.assign(instructors.get(i).getId(), courses.get(i).getId());
        }

        // exam, assignment and project for every course
        List<List<Assessment>> assessments = new ArrayList<>();
        for (Course course : courses) {
            String courseId = course.getId();
            List<Assessment> forCourse = new ArrayList<>();
            forCourse.add(UseCaseConfig.exams.create(new CreateAssessmentRequest(courseId, course.getCode() + " Final Exam", EXAM_MAX)));
            forCourse.add(UseCaseConfig.assignments.create(new CreateAssessmentRequest(courseId, course.getCode() + " Assignment 1", ASSIGNMENT_MAX)));
            forCourse.add(UseCaseConfig.projects.create(new CreateAssessmentRequest(courseId, course.getCode() + " Project", PROJECT_MAX)));
            assessments.add(forCourse);
        }

        // every student: open the current semester, register in all courses and get marks
        Semester semester = currentSemester(LocalDate.now());
        for (int s = 0; s < students.size(); s++) {
            String studentId = students.get(s).getId();
            UseCaseConfig.semesters.create(new CreateStudentSemesterRequest(studentId, semester));

            for (int c = 0; c < courses.size(); c++) {
                Enrollment enrollment = UseCaseConfig.enrollments.register(
                        new CreateEnrollmentRequest(studentId, courses.get(c).getId()));

                // small change per course so the courses do not all look the same
                double performance = Math.max(0, Math.min(1, PERFORMANCE[s] - 0.03 * c));
                for (Assessment assessment : assessments.get(c)) {
                    double grade = Math.round(assessment.getMaxGrade() * performance * 2) / 2.0;
                    UseCaseConfig.marks.create(new CreateMarkRequest(
                            enrollment.getId(), idOf(assessment), assessment.getType(), grade));
                }

                // the first course is finished, so it shows on the transcript and counts in the GPA
                if (c == 0) {
                    UseCaseConfig.enrollments.update(enrollment.getId(), new EnrollmentUpdate(EnrollmentStatus.COMPLETED));
                }
            }
        }
    }

    private static List<Instructor> createInstructors() {
        String[][] data = {
                {"Dr. Ahmed Hassan", "instructor1@grading.com", "01100000001"},
                {"Dr. Mona Khaled", "instructor2@grading.com", "01100000002"},
                {"Eng. Omar Fathy", "instructor3@grading.com", "01100000003"},
        };
        Title[] titles = {Title.PROFESSOR, Title.LECTURER, Title.TEACHING_ASSISTANT};

        List<Instructor> instructors = new ArrayList<>();
        for (int i = 0; i < data.length; i++) {
            String email = data[i][1];
            UseCaseConfig.instructors.create(new CreateInstructorRequest(
                    data[i][0], email, INSTRUCTOR_PASSWORD, data[i][2], titles[i], Department.SYSTEMS_BIOMEDICAL));
            // create() returns nothing, so read the instructor back by email
            instructors.add(UseCaseConfig.instructors.getAll().stream()
                    .filter(x -> x.getEmail().equals(email))
                    .findFirst()
                    .orElseThrow());
        }
        return instructors;
    }

    private static List<Course> createCourses() {
        LocalDate deadline = LocalDate.now().plusDays(30);
        List<Course> courses = new ArrayList<>();
        courses.add(UseCaseConfig.courses.create(new CreateCourseRequest("Object-Oriented Programming", "SBEG107", 3, deadline)));
        courses.add(UseCaseConfig.courses.create(new CreateCourseRequest("Data Structures", "SBEG201", 3, deadline)));
        courses.add(UseCaseConfig.courses.create(new CreateCourseRequest("Biomedical Signals", "SBEG215", 2, deadline)));
        return courses;
    }

    private static List<Student> createStudents() {
        String[] names = {
                "Youssef Ali", "Nour Ibrahim", "Karim Mostafa", "Salma Adel", "Hana Tarek",
                "Mahmoud Samir", "Laila Hossam", "Ziad Ashraf", "Farida Wael", "Adam Sherif",
        };

        List<Student> students = new ArrayList<>();
        for (int i = 0; i < names.length; i++) {
            students.add(UseCaseConfig.students.register(new CreateStudentRequest(
                    names[i], "student" + (i + 1) + "@grading.com", STUDENT_PASSWORD,
                    String.format("012000000%02d", i + 1), Department.SYSTEMS_BIOMEDICAL)));
        }
        return students;
    }

    // Assessment has no getId(); Exam, Assignment and Project get it from ICsvSerializable
    private static String idOf(Assessment assessment) {
        return ((ICsvSerializable) assessment).getId();
    }

    // same rule as EnrollmentUseCase: Feb-Jun = SPRING, Jul-Aug = SUMMER, otherwise FALL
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
