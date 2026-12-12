package com.grading.dto.StudentSemester;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class StudentSemesterOrderBy {
    private boolean year;
    private boolean gpa;
}
