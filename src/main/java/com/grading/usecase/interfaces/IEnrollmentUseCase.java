package com.grading.usecase.interfaces;

import java.util.List;

import com.grading.dto.Enrollment.CreateEnrollmentRequest;
import com.grading.dto.Enrollment.EnrollmentFilter;
import com.grading.dto.Enrollment.EnrollmentOrderBy;
import com.grading.dto.Enrollment.EnrollmentUpdate;
import com.grading.models.Enrollment;

public interface IEnrollmentUseCase {
    public Enrollment register(CreateEnrollmentRequest requestDto);
    public Enrollment getById(String id);
    public List<Enrollment> getAll();
    public List<Enrollment> getAll(EnrollmentFilter filter, EnrollmentOrderBy orderBy);
    public Enrollment update(String id, EnrollmentUpdate enrollmentDto);
    public void delete(String id);
    public void withdraw(String enrollmentId);
}
