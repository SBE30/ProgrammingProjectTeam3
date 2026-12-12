package com.grading.dto.Enrollment;

import lombok.AllArgsConstructor;
import lombok.Getter;

// input data for registering a student in a course: EnrollmentUseCase maps it to an Enrollment
@Getter
@AllArgsConstructor
public class CreateEnrollmentRequest {
    private String studentId;
    private String courseId;
}
