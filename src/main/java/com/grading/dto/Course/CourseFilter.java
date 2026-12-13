package com.grading.dto.Course;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CourseFilter {

    private String title;
    private String code;
    private String instructorId;
}
