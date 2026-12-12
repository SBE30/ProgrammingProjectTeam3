package com.grading.dto.Enrollment;

import com.grading.models.enums.EnrollmentStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class EnrollmentFilter {
    private String studentId;
    private String courseId;
    private String studentSemesterId;
    private EnrollmentStatus status;
}
