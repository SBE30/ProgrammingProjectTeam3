package com.grading.dto.Course;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CourseOrderBy {
    private boolean title;
    private boolean code;
    private boolean creditHours;
}
