
package com.grading.controller;

import java.util.List;

import com.grading.models.Course;
import com.grading.models.Student;
import com.grading.usecase.interfaces.IAssignInstructorUseCase;
import com.grading.usecase.interfaces.IInstructorCoursesUseCase;

public class CourseAssignmentController {

    private final IAssignInstructorUseCase assignInstructorUseCase;
    private final IInstructorCoursesUseCase instructorCoursesUseCase;

    public CourseAssignmentController(
            IAssignInstructorUseCase assignInstructorUseCase,
            IInstructorCoursesUseCase instructorCoursesUseCase) {

        this.assignInstructorUseCase = assignInstructorUseCase;
        this.instructorCoursesUseCase = instructorCoursesUseCase;
    }

    public void assign(String instructorId, String courseId) {
        assignInstructorUseCase.assignInstructorToCourse(instructorId, courseId);
    }

    public void unassign(String courseId) {
        assignInstructorUseCase.unassignInstructorFromCourse(courseId);
    }

    public List<Course> getCoursesByInstructor(String instructorId) {
        return instructorCoursesUseCase.getCoursesByInstructor(instructorId);
    }

    public List<Student> getStudentsInCourse(String courseId) {
        return instructorCoursesUseCase.getStudentsInCourse(courseId);
    }
}
