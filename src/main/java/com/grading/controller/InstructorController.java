package com.grading.controller;

import java.util.List;

import com.grading.dto.Instructor.CreateInstructorRequest;
import com.grading.dto.Instructor.InstructorFilter;
import com.grading.dto.Instructor.InstructorOrderBy;
import com.grading.dto.Instructor.InstructorUpdate;
import com.grading.exceptions.UnauthorizedException;
import com.grading.models.Course;
import com.grading.models.Instructor;
import com.grading.models.Student;
import com.grading.models.enums.Role;
import com.grading.security.Session;
import com.grading.usecase.interfaces.ICourseUseCase;
import com.grading.usecase.interfaces.IInstructorCoursesUseCase;
import com.grading.usecase.interfaces.IInstructorUseCase;

public class InstructorController {

    private final IInstructorUseCase _InstructorUseCase;
    private final IInstructorCoursesUseCase _InstructorCoursesUseCase;
    private final ICourseUseCase _CourseUseCase;
    private final Session _Session;

    public InstructorController(IInstructorUseCase instructorUseCase,
            IInstructorCoursesUseCase instructorCoursesUseCase,
            ICourseUseCase courseUseCase,
            Session session) {
        this._InstructorUseCase = instructorUseCase;
        this._InstructorCoursesUseCase = instructorCoursesUseCase;
        this._CourseUseCase = courseUseCase;
        this._Session = session;
    }

    public void create(CreateInstructorRequest request) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            _InstructorUseCase.create(request);
        } catch (Exception e) {
            throw e;
        }
    }

    public Instructor getById(String id) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Instructor instructor = _InstructorUseCase.getById(id);
            return instructor;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Instructor> getAll() {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Instructor> instructors = _InstructorUseCase.getAll();
            return instructors;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Instructor> getAll(InstructorFilter filter, InstructorOrderBy orderBy) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Instructor> instructors = _InstructorUseCase.getAll(filter, orderBy);
            return instructors;
        } catch (Exception e) {
            throw e;
        }
    }

    public void update(String id, InstructorUpdate instructor) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            _InstructorUseCase.update(id, instructor);
        } catch (Exception e) {
            throw e;
        }
    }

    public void delete(String id) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            _InstructorUseCase.delete(id);
        } catch (Exception e) {
            throw e;
        }
    }

    public Instructor getMyProfile() {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Instructor instructor = _InstructorUseCase.getById(_Session.getUserId());
            return instructor;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Course> getMyCourses() {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Course> courses = _InstructorCoursesUseCase.getCoursesByInstructor(_Session.getUserId());
            return courses;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Student> getStudentsInMyCourse(String courseId) {

        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Course course = _CourseUseCase.getById(courseId);
            if (course.getInstructorId() == null
                    || !course.getInstructorId().toString().equals(_Session.getUserId())) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Student> students = _InstructorCoursesUseCase.getStudentsInCourse(courseId);
            return students;
        } catch (Exception e) {
            throw e;
        }
    }
}
