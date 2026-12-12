package com.grading.controller;

import java.util.List;

import com.grading.dto.Mark.CreateMarkRequest;
import com.grading.dto.Mark.MarkFilter;
import com.grading.dto.Mark.MarkOrderBy;
import com.grading.dto.Mark.MarkUpdate;
import com.grading.exceptions.UnauthorizedException;
import com.grading.models.Course;
import com.grading.models.Enrollment;
import com.grading.models.Mark;
import com.grading.models.enums.Role;
import com.grading.security.Session;
import com.grading.usecase.interfaces.ICourseUseCase;
import com.grading.usecase.interfaces.IEnrollmentUseCase;
import com.grading.usecase.interfaces.IMarkUseCase;

public class MarkController {

    private final IMarkUseCase _MarkUseCase;
    private final IEnrollmentUseCase _EnrollmentUseCase;
    private final ICourseUseCase _CourseUseCase;
    private final Session _Session;

    public MarkController(IMarkUseCase markUseCase,
            IEnrollmentUseCase enrollmentUseCase,
            ICourseUseCase courseUseCase,
            Session session) {
        this._MarkUseCase = markUseCase;
        this._EnrollmentUseCase = enrollmentUseCase;
        this._CourseUseCase = courseUseCase;
        this._Session = session;
    }

    public Mark create(CreateMarkRequest request) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR
                    || !instructorTeachesEnrollmentCourse(request.getEnrollmentId())) {
                throw new UnauthorizedException("user is not authorized");
            }

            Mark mark = _MarkUseCase.create(request);
            return mark;
        } catch (Exception e) {
            throw e;
        }
    }

    public Mark getById(String id) {
        try {
            if (_Session.isLoggedIn() == false
                    || (_Session.getRole() != Role.ADMINISTRATOR && _Session.getRole() != Role.INSTRUCTOR)) {
                throw new UnauthorizedException("user is not authorized");
            }
            Mark mark = _MarkUseCase.getById(id);
            if (_Session.getRole() == Role.INSTRUCTOR
                    && !instructorTeachesEnrollmentCourse(mark.getEnrollmentId().toString())) {
                throw new UnauthorizedException("user is not authorized");
            }
            return mark;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Mark> getAll(String enrollmentId) {
        try {
            if (_Session.isLoggedIn() == false
                    || (_Session.getRole() != Role.ADMINISTRATOR
                            && !(_Session.getRole() == Role.INSTRUCTOR
                                    && instructorTeachesEnrollmentCourse(enrollmentId)))) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Mark> marks = _MarkUseCase.getAll(enrollmentId);
            return marks;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Mark> getAll(String enrollmentId, MarkFilter filter, MarkOrderBy orderBy) {
        try {
            if (_Session.isLoggedIn() == false
                    || (_Session.getRole() != Role.ADMINISTRATOR
                            && !(_Session.getRole() == Role.INSTRUCTOR
                                    && instructorTeachesEnrollmentCourse(enrollmentId)))) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Mark> marks = _MarkUseCase.getAll(enrollmentId, filter, orderBy);
            return marks;
        } catch (Exception e) {
            throw e;
        }
    }

    public Mark update(String id, MarkUpdate markDto) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Mark mark = _MarkUseCase.getById(id);
            if (!instructorTeachesEnrollmentCourse(mark.getEnrollmentId().toString())) {
                throw new UnauthorizedException("user is not authorized");
            }

            Mark updatedMark = _MarkUseCase.update(id, markDto);
            return updatedMark;
        } catch (Exception e) {
            throw e;
        }
    }

    public void delete(String id) {
        try {
            if (_Session.isLoggedIn() == false
                    || (_Session.getRole() != Role.ADMINISTRATOR && _Session.getRole() != Role.INSTRUCTOR)) {
                throw new UnauthorizedException("user is not authorized");
            }
            if (_Session.getRole() == Role.INSTRUCTOR) {
                Mark mark = _MarkUseCase.getById(id);
                if (!instructorTeachesEnrollmentCourse(mark.getEnrollmentId().toString())) {
                    throw new UnauthorizedException("user is not authorized");
                }
            }
            _MarkUseCase.delete(id);
        } catch (Exception e) {
            throw e;
        }
    }

    // true if the session instructor teaches the course of this enrollment
    private boolean instructorTeachesEnrollmentCourse(String enrollmentId) {
        Enrollment enrollment = _EnrollmentUseCase.getById(enrollmentId);
        Course course = _CourseUseCase.getById(enrollment.getCourseId().toString());
        return course.getInstructorId() != null
                && course.getInstructorId().toString().equals(_Session.getUserId());
    }
}
