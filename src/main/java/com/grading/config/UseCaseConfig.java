package com.grading.config;

import com.grading.usecase.AdministratorUseCase;
import com.grading.usecase.AssignInstructorUseCase;
import com.grading.usecase.AssignmentUseCase;
import com.grading.usecase.AtRiskStudentsUseCase;
import com.grading.usecase.AuthUseCase;
import com.grading.usecase.CourseStatisticsUseCase;
import com.grading.usecase.CourseUseCase;
import com.grading.usecase.EnrollmentUseCase;
import com.grading.usecase.ExamUseCase;
import com.grading.usecase.InstructorCoursesUseCase;
import com.grading.usecase.InstructorUseCase;
import com.grading.usecase.MarkUseCase;
import com.grading.usecase.ProjectUseCase;
import com.grading.usecase.StudentSemesterUseCase;
import com.grading.usecase.StudentUseCase;
import com.grading.usecase.TopStudentsUseCase;
import com.grading.usecase.TranscriptUseCase;
import com.grading.usecase.interfaces.IAdministratorUseCase;
import com.grading.usecase.interfaces.IAssignInstructorUseCase;
import com.grading.usecase.interfaces.IAssignmentUseCase;
import com.grading.usecase.interfaces.IAtRiskStudentsUseCase;
import com.grading.usecase.interfaces.IAuthUseCase;
import com.grading.usecase.interfaces.ICourseStatisticsUseCase;
import com.grading.usecase.interfaces.ICourseUseCase;
import com.grading.usecase.interfaces.IEnrollmentUseCase;
import com.grading.usecase.interfaces.IExamUseCase;
import com.grading.usecase.interfaces.IInstructorCoursesUseCase;
import com.grading.usecase.interfaces.IInstructorUseCase;
import com.grading.usecase.interfaces.IMarkUseCase;
import com.grading.usecase.interfaces.IProjectUseCase;
import com.grading.usecase.interfaces.IStudentSemesterUseCase;
import com.grading.usecase.interfaces.IStudentUseCase;
import com.grading.usecase.interfaces.ITopStudentsUseCase;
import com.grading.usecase.interfaces.ITranscriptUseCase;

public class UseCaseConfig {

    // Users and auth
    public static final IAuthUseCase auth = new AuthUseCase();
    public static final IStudentUseCase students = new StudentUseCase();
    public static final IInstructorUseCase instructors = new InstructorUseCase();
    public static final IAdministratorUseCase admins = new AdministratorUseCase();

    // Courses and enrollment
    public static final ICourseUseCase courses = new CourseUseCase();
    public static final IAssignInstructorUseCase assignInstructor = new AssignInstructorUseCase();
    public static final IInstructorCoursesUseCase instructorCourses = new InstructorCoursesUseCase();
    public static final IEnrollmentUseCase enrollments = new EnrollmentUseCase();
    public static final IStudentSemesterUseCase semesters = new StudentSemesterUseCase();

    // Assessments and marks
    public static final IExamUseCase exams = new ExamUseCase();
    public static final IAssignmentUseCase assignments = new AssignmentUseCase();
    public static final IProjectUseCase projects = new ProjectUseCase();
    public static final IMarkUseCase marks = new MarkUseCase();

    // Reports
    public static final ITranscriptUseCase transcripts = new TranscriptUseCase(
            RepositoryConfig.enrollments, RepositoryConfig.courses, RepositoryConfig.students);
    public static final ICourseStatisticsUseCase courseStatistics = new CourseStatisticsUseCase(
            RepositoryConfig.courses, RepositoryConfig.enrollments);
    public static final ITopStudentsUseCase topStudents = new TopStudentsUseCase(
            RepositoryConfig.enrollments, RepositoryConfig.courses, RepositoryConfig.students);
    public static final IAtRiskStudentsUseCase atRiskStudents = new AtRiskStudentsUseCase(
            RepositoryConfig.enrollments, RepositoryConfig.courses, RepositoryConfig.students);
}
