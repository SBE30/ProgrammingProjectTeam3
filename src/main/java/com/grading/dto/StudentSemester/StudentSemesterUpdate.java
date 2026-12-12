package com.grading.dto.StudentSemester;

import com.grading.models.enums.Semester;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class StudentSemesterUpdate {
    private Integer year;
    private Semester semester;
    private Double gpa;
    private Integer creditHours;
}
