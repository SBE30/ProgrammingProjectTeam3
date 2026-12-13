package com.grading.dto.courseStatistics;

import java.util.Map;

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
    private Map<Grade, Integer> distribution;

}
