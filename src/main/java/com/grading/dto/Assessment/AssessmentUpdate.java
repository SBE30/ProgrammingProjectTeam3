package com.grading.dto.Assessment;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

// only maxGrade can be changed (null = keep the old value)
@Getter
@Setter
@AllArgsConstructor
public class AssessmentUpdate {
    private Integer maxGrade;
}
