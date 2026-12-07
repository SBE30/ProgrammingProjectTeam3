package com.grading.models.results;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

// immutable result: no setters
@Getter
@AllArgsConstructor
public class Transcript {

    private String studentId;
    private String studentName;
    private double gpa;
    private int totalCreditHours;
    private List<TranscriptLine> lines;

}
