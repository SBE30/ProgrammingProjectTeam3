package com.grading.dto.Assessment;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

// maxGrade: highest maxGrade first, minGrade: lowest maxGrade first
@Getter
@Setter
@AllArgsConstructor
public class AssessmentOrderBy {
    private boolean maxGrade;
    private boolean minGrade;
}
