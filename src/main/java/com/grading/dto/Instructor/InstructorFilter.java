package com.grading.dto.Instructor;

import com.grading.models.enums.Department;
import com.grading.models.enums.Title;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class InstructorFilter {

    private String name;
    private String email;
    private String phone;
    private Title title;
    private Department department;
}
