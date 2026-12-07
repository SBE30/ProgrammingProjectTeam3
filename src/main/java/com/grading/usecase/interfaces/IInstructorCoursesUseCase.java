package com.grading.usecase.interfaces;

import java.util.List;

import com.grading.exceptions.NotFoundException;
import com.grading.models.Course;
import com.grading.models.Student;

public interface IInstructorCoursesUseCase {
    public List<Course> getCoursesByInstructor(String instructorId) throws NotFoundException;
    public List<Student> getStudentsInCourse(String courseId);
}
