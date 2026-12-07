package com.grading.usecase.interfaces;

import java.util.List;

import com.grading.models.Enrollment;
import com.grading.models.Student;

public interface ITopStudentsUseCase {
    public List<Enrollment> getTopStudents(String courseId, int n);
    public List<Student> getTopStudents(int n);
}
