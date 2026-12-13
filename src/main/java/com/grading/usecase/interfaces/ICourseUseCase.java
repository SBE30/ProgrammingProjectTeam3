package com.grading.usecase.interfaces;

import java.util.List;

import com.grading.dto.Course.CourseFilter;
import com.grading.dto.Course.CourseOrderBy;
import com.grading.dto.Course.CourseUpdate;
import com.grading.dto.Course.CreateCourseRequest;
import com.grading.models.Course;

public interface ICourseUseCase {
    public Course create(CreateCourseRequest requestDto);
    public Course getById(String id);
    public List<Course> getAll();
    public List<Course> getAll(CourseFilter filter, CourseOrderBy orderBy);
    public Course update(String id, CourseUpdate courseDto);
    public void delete(String id);
}
