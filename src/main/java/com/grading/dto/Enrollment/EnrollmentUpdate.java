package com.grading.dto.Enrollment;

import com.grading.models.enums.EnrollmentStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class EnrollmentUpdate {
    private EnrollmentStatus status;
}
