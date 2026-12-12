package com.grading.dto.StudentSemester;

import com.grading.models.enums.Semester;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class StudentSemesterFilter {
    private String studentId;
    private Integer year;
    private Semester semester;
}
