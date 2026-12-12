package com.grading.dto.Mark;

import com.grading.models.enums.AssessmentType;

import lombok.AllArgsConstructor;
import lombok.Getter;

// input data for creating a mark: MarkUseCase maps it to a Mark
@Getter
@AllArgsConstructor
public class CreateMarkRequest {
    private String enrollmentId;
    private String assessmentId;
    private AssessmentType assessmentType;
    private double grade;
}
