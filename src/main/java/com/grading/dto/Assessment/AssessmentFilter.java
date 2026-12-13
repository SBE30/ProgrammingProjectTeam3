package com.grading.dto.Assessment;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

// keeps assessments whose maxGrade is between minGrade and maxGrade (null = no limit)
@Getter
@Setter
@AllArgsConstructor
public class AssessmentFilter {
    private Integer minGrade;
    private Integer maxGrade;
}
