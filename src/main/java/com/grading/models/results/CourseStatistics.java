package com.grading.models.results;

import java.util.HashMap;

import com.grading.models.enums.Grade;

import lombok.AllArgsConstructor;
import lombok.Getter;

// immutable result: no setters
@Getter
@AllArgsConstructor
public class CourseStatistics {

    private String courseId;
    private double average;
    private double highest;
    private double lowest;
    private double passRate;
    private int studentCount;
    // number of students per letter grade (histogram)
    private HashMap<Grade, Integer> distribution;

}
