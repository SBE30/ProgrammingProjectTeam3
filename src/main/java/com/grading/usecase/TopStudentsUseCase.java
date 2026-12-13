package com.grading.usecase;

import java.util.Comparator;
import java.util.List;
import com.grading.usecase.interfaces.*;
import com.grading.repo.*;
import com.grading.models.*;
import com.grading.models.enums.EnrollmentStatus;
import com.grading.exceptions.*;


public class TopStudentsUseCase implements ITopStudentsUseCase {

    private final IRepository<Enrollment> enrollmentRepo;
    private final IRepository<Course> courseRepo;
    private final IRepository<Student> studentRepo;

    public TopStudentsUseCase(IRepository<Enrollment> enrollmentRepo,
                              IRepository<Course> courseRepo,
                              IRepository<Student> studentRepo) {
        this.enrollmentRepo = enrollmentRepo;
        this.courseRepo = courseRepo;
        this.studentRepo = studentRepo;
    }

    @Override
    public List<Enrollment> getTopStudents(String courseId, int n)
    {
        if (n < 0) {
            throw new IllegalArgumentException("n must not be negative: " + n);
        }
        if (courseRepo.getById(courseId) == null) {
            throw new NotFoundException("Course not found: " + courseId);
        }

        Comparator<Enrollment> highestGrade =
                Comparator.comparingDouble(Enrollment::getStudentGrade).reversed()
                        .thenComparing(Enrollment::getId);

        return enrollmentRepo.getAll(
                        e -> String.valueOf(e.getCourseId()).equals(courseId)
                                && e.getStatus() != EnrollmentStatus.WITHDRAWN,
                        highestGrade)
                .stream()
                .limit(n)
                .toList();
    }

    @Override
    public List<Student> getTopStudents(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n must not be negative: " + n);
        }

        Comparator<Student> highestGpa =
                Comparator.comparingDouble(Student::getGpa).reversed()
                        .thenComparing(Student::getId);

        return studentRepo.getAll(s -> true, highestGpa)
                .stream()
                .limit(n)
                .toList();
    }

    
}