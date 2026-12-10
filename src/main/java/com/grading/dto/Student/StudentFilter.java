package com.grading.dto.Student;

import com.grading.models.enums.Department;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class StudentFilter {

    private Department department;
    private String name;
    private String phone;
}
