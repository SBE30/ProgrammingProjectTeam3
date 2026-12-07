package com.grading.usecase.interfaces;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import com.grading.models.Enrollment;

public interface IEnrollmentUseCase {
    public void create(Enrollment enrollment);
    public Enrollment getById(String id);
    public List<Enrollment> getAll();
    public List<Enrollment> getAll(Predicate<Enrollment> filter, Comparator<Enrollment> orderBy);
    public void update(Enrollment enrollment);
    public void delete(String id);
    public Enrollment register(String studentId, String courseId);
    public void withdraw(String enrollmentId);
}
