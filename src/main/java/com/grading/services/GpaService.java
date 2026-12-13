package com.grading.services;

import java.util.List;

import com.grading.config.RepositoryConfig;
import com.grading.exceptions.NotFoundException;
import com.grading.models.Course;
import com.grading.models.Enrollment;
import com.grading.models.Student;
import com.grading.models.StudentSemester;
import com.grading.models.enums.EnrollmentStatus;
import com.grading.models.enums.Grade;
import com.grading.repo.IRepository;
import com.grading.services.interfaces.IGpaService;

public class GpaService implements IGpaService {

    private final IRepository<Student> _Student = RepositoryConfig.students;
    private final IRepository<StudentSemester> _StudentSemester = RepositoryConfig.semesters;
    private final IRepository<Enrollment> _Enrollment = RepositoryConfig.enrollments;
    private final IRepository<Course> _Course = RepositoryConfig.courses;

    // cut-offs out of 100, the same ones TranscriptUseCase and CourseStatisticsUseCase used before
    @Override
    public Grade toGrade(double studentGrade) {
        if (studentGrade >= 97) return Grade.AP;
        if (studentGrade >= 93) return Grade.A;
        if (studentGrade >= 89) return Grade.AM;
        if (studentGrade >= 84) return Grade.BP;
        if (studentGrade >= 80) return Grade.B;
        if (studentGrade >= 76) return Grade.BM;
        if (studentGrade >= 73) return Grade.CP;
        if (studentGrade >= 70) return Grade.C;
        if (studentGrade >= 67) return Grade.CM;
        if (studentGrade >= 64) return Grade.DP;
        if (studentGrade >= 60) return Grade.D;
        return Grade.F;
    }

    // GPA = sum(grade points * credit hours) / sum(credit hours), over COMPLETED enrollments only.
    // An F counts in the GPA with 0 points. creditHours = hours of passed courses only (same as the transcript).
    @Override
    public void recalculate(String studentId) {
        Student student = _Student.getById(studentId);
        if (student == null) {
            throw new NotFoundException("Student", studentId);
        }

        List<Enrollment> completed = _Enrollment.getAll(
                e -> e.getStudentId().toString().equals(studentId)
                        && e.getStatus() == EnrollmentStatus.COMPLETED,
                null);

        List<StudentSemester> semesters = _StudentSemester.getAll(
                s -> s.getStudentId().toString().equals(studentId), null);

        for (StudentSemester semester : semesters) {
            List<Enrollment> inSemester = completed.stream()
                    .filter(e -> e.getStudentSemesterId().toString().equals(semester.getId()))
                    .toList();
            Result result = calculate(inSemester);
            semester.setGpa(result.gpa);
            semester.setCreditHours(result.earnedHours);
            _StudentSemester.update(semester);
        }

        Result total = calculate(completed);
        student.setGpa(total.gpa);
        student.setCreditHours(total.earnedHours);
        _Student.update(student);
    }

    private Result calculate(List<Enrollment> enrollments) {
        double points = 0;
        int attemptedHours = 0;
        int earnedHours = 0;

        for (Enrollment enrollment : enrollments) {
            Course course = _Course.getById(enrollment.getCourseId().toString());
            if (course == null) {
                throw new NotFoundException("Course", enrollment.getCourseId().toString());
            }
            int hours = course.getCreditHours();
            Grade grade = toGrade(enrollment.getStudentGrade());

            points += grade.getGrade() * hours;
            attemptedHours += hours;
            if (grade != Grade.F) {
                earnedHours += hours;
            }
        }

        double gpa = attemptedHours == 0 ? 0 : Math.round(points / attemptedHours * 100) / 100.0;
        return new Result(gpa, earnedHours);
    }

    private record Result(double gpa, int earnedHours) {
    }
}
