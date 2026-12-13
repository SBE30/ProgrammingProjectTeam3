package com.grading.dto.Assessment;

import lombok.AllArgsConstructor;
import lombok.Getter;

// input data for creating an exam, assignment or project
@Getter
@AllArgsConstructor
public class CreateAssessmentRequest {
    private String courseId;
    private int maxGrade;
}
