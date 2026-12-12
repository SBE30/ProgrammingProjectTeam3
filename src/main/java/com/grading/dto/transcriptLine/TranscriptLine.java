package com.grading.dto.transcriptLine;

import com.grading.models.enums.Grade;

import lombok.AllArgsConstructor;
import lombok.Getter;

// immutable result: no setters
@Getter
@AllArgsConstructor
public class TranscriptLine {

    private String courseId;
    private String courseCode;
    private int creditHours;
    private double studentGrade;
    private Grade grade;

}
