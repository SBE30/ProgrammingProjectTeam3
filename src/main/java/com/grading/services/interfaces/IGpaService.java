package com.grading.services.interfaces;

import com.grading.models.enums.Grade;

public interface IGpaService {

    // letter grade for a course total out of 100
    Grade toGrade(double studentGrade);

    // recalculates the GPA and credit hours of every semester of the student, then of the student, and saves them
    void recalculate(String studentId);
}
