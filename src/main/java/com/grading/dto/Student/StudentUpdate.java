package com.grading.dto.Student;

import com.grading.models.enums.Department;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class StudentUpdate {

    private String name;
    private String phone;
    private Department department;

}
