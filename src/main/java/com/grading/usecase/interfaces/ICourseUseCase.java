package com.grading.usecase.interfaces;

import java.util.List;
import com.grading.models.Course;


public interface ICourseUseCase {

    Course create(CreateCourseRequest request);

    Course getById(String id);

    List<Course> getAll();

    List<Course> getAll(CourseFilter filter, CourseOrderBy orderBy);

    Course update(String id, CourseUpdate dto);

    void delete(String id);
}
