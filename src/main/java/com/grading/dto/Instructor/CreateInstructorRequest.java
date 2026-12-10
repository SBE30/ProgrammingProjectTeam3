package com.grading.dto.Instructor;

import com.grading.models.enums.Department;
import com.grading.models.enums.Title;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

// input data for creating an instructor: InstructorUseCase maps it to an Instructor
@Getter
@Setter
@AllArgsConstructor
public class CreateInstructorRequest {

    private String name;
    private String email;
    private String password;
    private String phone;
    private Title title;
    private Department department;

}
