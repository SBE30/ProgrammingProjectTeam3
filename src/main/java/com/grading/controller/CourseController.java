package com.grading.controller;

import java.util.List;

import com.grading.dto.Course.CourseFilter;
import com.grading.dto.Course.CourseOrderBy;
import com.grading.dto.Course.CourseUpdate;
import com.grading.dto.Course.CreateCourseRequest;
import com.grading.exceptions.UnauthorizedException;
import com.grading.models.Course;
import com.grading.models.enums.Role;
import com.grading.security.Session;
import com.grading.usecase.interfaces.ICourseUseCase;

public class CourseController {

    private final ICourseUseCase _CourseUseCase;
    private final Session _Session;

    public CourseController(ICourseUseCase courseUseCase, Session session) {
        this._CourseUseCase = courseUseCase;
        this._Session = session;
    }

    public Course create(CreateCourseRequest request) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Course course = _CourseUseCase.create(request);
            return course;
        } catch (Exception e) {
            throw e;
        }
    }

    public Course getById(String id) {
        try {
            // any logged-in user can read courses (access matrix)
            if (_Session.isLoggedIn() == false) {
                throw new UnauthorizedException("user is not authorized");
            }
            Course course = _CourseUseCase.getById(id);
            return course;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Course> getAll() {
        try {
            // any logged-in user can read courses (access matrix)
            if (_Session.isLoggedIn() == false) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Course> courses = _CourseUseCase.getAll();
            return courses;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Course> getAll(CourseFilter filter, CourseOrderBy orderBy) {
        try {
            // any logged-in user can read courses (access matrix)
            if (_Session.isLoggedIn() == false) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Course> courses = _CourseUseCase.getAll(filter, orderBy);
            return courses;
        } catch (Exception e) {
            throw e;
        }
    }

    public Course update(String id, CourseUpdate courseDto) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Course course = _CourseUseCase.update(id, courseDto);
            return course;
        } catch (Exception e) {
            throw e;
        }
    }

    public void delete(String id) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            _CourseUseCase.delete(id);
        } catch (Exception e) {
            throw e;
        }
    }
}
