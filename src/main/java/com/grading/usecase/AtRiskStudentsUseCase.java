package com.grading.usecase;
import com.grading.usecase.interfaces.*;
import com.grading.exceptions.*;
import com.grading.models.*;
import com.grading.repo.*;
import com.grading.models.enums.*;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.function.Predicate;

public class AtRiskStudentsUseCase implements IAtRiskStudentsUseCase {

    private final IRepository<Enrollment> enrollmentRepo;
    private final IRepository<Course> courseRepo;

    private final IRepository<Student> studentRepo;

    public AtRiskStudentsUseCase(IRepository<Enrollment> enrollmentRepo,
                                 IRepository<Course> courseRepo,
                                 IRepository<Student> studentRepo) {
        this.enrollmentRepo = enrollmentRepo;
        this.courseRepo = courseRepo;
        this.studentRepo = studentRepo;
    }

    /** Enrollments in one course with a mark below the threshold, lowest first. */
    @Override
    public List<Enrollment> getAtRisk(String courseId, double threshold) {
        if (courseRepo.getById(courseId) == null) {
            throw new NotFoundException("Course not found: " + courseId);
        }
        return findBelow(threshold,
                e -> String.valueOf(e.getCourseId()).equals(courseId));
    }

    /** Enrollments in any course with a mark below the threshold, lowest first. */
    @Override
    public List<Enrollment> getAtRisk(double threshold) {
        return findBelow(threshold, e -> true);
    }

    /** Enrolled students with a GPA below the threshold, lowest first. */
    @Override
    public List<Student> getAtRiskGpa(double threshold) {
        Set<String> enrolledIds = enrollmentRepo.getAll().stream()
                .map(e -> String.valueOf(e.getStudentId()))
                .collect(Collectors.toSet());

        Comparator<Student> lowestGpa =
                Comparator.comparingDouble(Student::getGpa)
                        .thenComparing(Student::getId);

        return studentRepo.getAll(
                s -> enrolledIds.contains(s.getId()) && s.getGpa() < threshold,
                lowestGpa);
    }

    private List<Enrollment> findBelow(double threshold, Predicate<Enrollment> scope) {
        Predicate<Enrollment> atRisk = e ->
                e.getStatus() != EnrollmentStatus.WITHDRAWN
                        && e.getStudentGrade() < threshold;

        Comparator<Enrollment> lowestGrade =
                Comparator.comparingDouble(Enrollment::getStudentGrade)
                        .thenComparing(Enrollment::getId);

        return enrollmentRepo.getAll(scope.and(atRisk), lowestGrade);
    }
}