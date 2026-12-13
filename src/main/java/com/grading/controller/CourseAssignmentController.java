package com.grading.controller;

import java.util.List;

import com.grading.exceptions.UnauthorizedException;
import com.grading.models.Course;
import com.grading.models.Student;
import com.grading.models.enums.Role;
import com.grading.security.Session;
import com.grading.usecase.interfaces.IAssignInstructorUseCase;
import com.grading.usecase.interfaces.IInstructorCoursesUseCase;

public class CourseAssignmentController {

    private final IAssignInstructorUseCase _AssignInstructorUseCase;
    private final IInstructorCoursesUseCase _InstructorCoursesUseCase;
    private final Session _Session;

    public CourseAssignmentController(IAssignInstructorUseCase assignInstructorUseCase,
            IInstructorCoursesUseCase instructorCoursesUseCase, Session session) {
        this._AssignInstructorUseCase = assignInstructorUseCase;
        this._InstructorCoursesUseCase = instructorCoursesUseCase;
        this._Session = session;
    }

    public void assign(String instructorId, String courseId) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            _AssignInstructorUseCase.assign(instructorId, courseId);
        } catch (Exception e) {
            throw e;
        }
    }

    public void unassign(String courseId) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            _AssignInstructorUseCase.unassign(courseId);
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Course> getCoursesByInstructor(String instructorId) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Course> courses = _InstructorCoursesUseCase.getCoursesByInstructor(instructorId);
            return courses;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Student> getStudentsInCourse(String courseId) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Student> students = _InstructorCoursesUseCase.getStudentsInCourse(courseId);
            return students;
        } catch (Exception e) {
            throw e;
        }
    }
}
