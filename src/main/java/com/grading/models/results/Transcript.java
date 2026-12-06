package com.grading.models.results;

import java.util.ArrayList;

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
    private ArrayList<TranscriptLine> lines;

}
