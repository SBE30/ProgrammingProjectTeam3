package com.grading.dto.Assessment;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

// only title and maxGrade can be changed (null = keep the old value)
@Getter
@Setter
@AllArgsConstructor
public class AssessmentUpdate {
    private String title;
    private Integer maxGrade;
}
