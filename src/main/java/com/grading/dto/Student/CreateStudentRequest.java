package com.grading.dto.Student;

import com.grading.models.enums.Department;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

// input data for creating a student: StudentUseCase maps it to a Student
@Getter
@Setter
@AllArgsConstructor
public class CreateStudentRequest {

    private String name;
    private String email;
    private String password;
    private String phone;
    private Department department;

}
