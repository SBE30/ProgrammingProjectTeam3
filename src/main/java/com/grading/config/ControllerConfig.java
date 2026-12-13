package com.grading.config;

import com.grading.controller.AdministratorController;
import com.grading.controller.AssignmentController;
import com.grading.controller.AuthController;
import com.grading.controller.CourseAssignmentController;
import com.grading.controller.CourseController;
import com.grading.controller.EnrollmentController;
import com.grading.controller.ExamController;
import com.grading.controller.InstructorController;
import com.grading.controller.MarkController;
import com.grading.controller.ProjectController;
import com.grading.controller.ReportController;
import com.grading.controller.StudentController;
import com.grading.controller.StudentSemesterController;

public class ControllerConfig {

    // Users and auth
    public static final AuthController auth = new AuthController(
            UseCaseConfig.auth, SessionConfig.session);
    public static final StudentController students = new StudentController(
            UseCaseConfig.students, UseCaseConfig.enrollments, UseCaseConfig.transcripts, SessionConfig.session);
    public static final InstructorController instructors = new InstructorController(
            UseCaseConfig.instructors, UseCaseConfig.instructorCourses, UseCaseConfig.courses, SessionConfig.session);
    public static final AdministratorController admins = new AdministratorController(
            UseCaseConfig.admins, SessionConfig.session);

    // Courses and enrollment
    public static final CourseController courses = new CourseController(
            UseCaseConfig.courses, SessionConfig.session);
    public static final CourseAssignmentController courseAssignments = new CourseAssignmentController(
            UseCaseConfig.assignInstructor, UseCaseConfig.instructorCourses, SessionConfig.session);
    public static final EnrollmentController enrollments = new EnrollmentController(
            UseCaseConfig.enrollments, SessionConfig.session);
    public static final StudentSemesterController semesters = new StudentSemesterController(
            UseCaseConfig.semesters, SessionConfig.session);

    // Assessments and marks
    public static final ExamController exams = new ExamController(
            UseCaseConfig.exams, UseCaseConfig.courses, SessionConfig.session);
    public static final AssignmentController assignments = new AssignmentController(
            UseCaseConfig.assignments, UseCaseConfig.courses, SessionConfig.session);
    public static final ProjectController projects = new ProjectController(
            UseCaseConfig.projects, UseCaseConfig.courses, SessionConfig.session);
    public static final MarkController marks = new MarkController(
            UseCaseConfig.marks, UseCaseConfig.enrollments, UseCaseConfig.courses, SessionConfig.session);

    // Reports
    public static final ReportController reports = new ReportController(
            UseCaseConfig.courseStatistics, UseCaseConfig.topStudents, UseCaseConfig.atRiskStudents,
            UseCaseConfig.transcripts, SessionConfig.session);
}
