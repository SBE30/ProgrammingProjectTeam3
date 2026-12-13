
package com.grading.controller;

import java.util.List;

import com.grading.dto.Course.CreateCourseRequest;
import com.grading.dto.Course.CourseFilter;
import com.grading.dto.Course.CourseOrderBy;
import com.grading.dto.Course.CourseUpdate;
import com.grading.models.Course;
import com.grading.usecase.interfaces.ICourseUseCase;

public class CourseController {

    private final ICourseUseCase courseUseCase;

    public CourseController(ICourseUseCase courseUseCase) {
        this.courseUseCase = courseUseCase;
    }

    public Course create(CreateCourseRequest request) {
        return courseUseCase.create(request);
    }

    public Course getById(String id) {
        return courseUseCase.getById(id);
    }

    public List<Course> getAll() {
        return courseUseCase.getAll();
    }

    public List<Course> getAll(CourseFilter filter, CourseOrderBy orderBy) {
        return courseUseCase.getAll(filter, orderBy);
    }

    public Course update(String id, CourseUpdate dto) {
        return courseUseCase.update(id, dto);
    }

    public void delete(String id) {
        courseUseCase.delete(id);
    }
}
