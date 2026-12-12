package com.grading.dto.Mark;

import com.grading.models.enums.AssessmentType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class MarkFilter {
    private AssessmentType assessmentType;
}
