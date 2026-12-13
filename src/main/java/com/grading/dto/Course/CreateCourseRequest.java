package com.grading.dto.Course;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CreateCourseRequest {

    private String title;
    private String code;
    private int creditHours;
    private LocalDate withdrawalDeadline;

}
