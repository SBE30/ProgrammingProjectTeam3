package com.grading.usecase.interfaces;

import java.util.List;

import com.grading.models.Enrollment;
import com.grading.models.Student;

public interface IAtRiskStudentsUseCase {
    public List<Enrollment> getAtRisk(String courseId, double threshold);
    public List<Enrollment> getAtRisk(double threshold);
    public List<Student> getAtRiskGpa(double threshold);
}
