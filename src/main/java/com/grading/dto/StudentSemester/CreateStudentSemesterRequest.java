package com.grading.dto.StudentSemester;

import com.grading.models.enums.Semester;

import lombok.AllArgsConstructor;
import lombok.Getter;

// input data for creating a student semester: StudentSemesterUseCase maps it to a StudentSemester
@Getter
@AllArgsConstructor
public class CreateStudentSemesterRequest {
    private String studentId;
    private int year;
    private Semester semester;
}
