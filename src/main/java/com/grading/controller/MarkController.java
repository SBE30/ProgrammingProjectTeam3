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
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            ensureInstructorOwnsEnrollmentCourse(request.getEnrollmentId());

            Mark mark = _MarkUseCase.create(request);
            return mark;
        } catch (Exception e) {
            throw e;
        }
    }

    public Mark getById(String id) {
        try {
            if (_Session.isLoggedIn() == false) {
                throw new UnauthorizedException("user is not authorized");
            }
            Mark mark = _MarkUseCase.getById(id);
            authorizeReadForEnrollment(mark.getEnrollmentId().toString());
            return mark;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Mark> getAll(String enrollmentId) {
        try {
            if (_Session.isLoggedIn() == false) {
                throw new UnauthorizedException("user is not authorized");
            }
            authorizeReadForEnrollment(enrollmentId);
            List<Mark> marks = _MarkUseCase.getAll(enrollmentId);
            return marks;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Mark> getAll(String enrollmentId, MarkFilter filter, MarkOrderBy orderBy) {
        try {
            if (_Session.isLoggedIn() == false) {
                throw new UnauthorizedException("user is not authorized");
            }
            authorizeReadForEnrollment(enrollmentId);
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
            ensureInstructorOwnsEnrollmentCourse(mark.getEnrollmentId().toString());

            Mark updatedMark = _MarkUseCase.update(id, markDto);
            return updatedMark;
        } catch (Exception e) {
            throw e;
        }
    }

    public void delete(String id) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            _MarkUseCase.delete(id);
        } catch (Exception e) {
            throw e;
        }
    }

    private void ensureInstructorOwnsEnrollmentCourse(String enrollmentId) {
        Enrollment enrollment = _EnrollmentUseCase.getById(enrollmentId);
        Course course = _CourseUseCase.getById(enrollment.getCourseId().toString());
        if (course.getInstructorId() == null
                || !course.getInstructorId().toString().equals(_Session.getUserId())) {
            throw new UnauthorizedException("user is not authorized");
        }
    }

    private void authorizeReadForEnrollment(String enrollmentId) {
        if (_Session.getRole() == Role.ADMINISTRATOR) {
            return;
        }
        if (_Session.getRole() == Role.INSTRUCTOR) {
            ensureInstructorOwnsEnrollmentCourse(enrollmentId);
            return;
        }
        if (_Session.getRole() == Role.STUDENT) {
            Enrollment enrollment = _EnrollmentUseCase.getById(enrollmentId);
            if (!enrollment.getStudentId().toString().equals(_Session.getUserId())) {
                throw new UnauthorizedException("user is not authorized");
            }
            return;
        }
        throw new UnauthorizedException("user is not authorized");
    }
}
