package com.grading.controller;

import java.util.List;

import com.grading.dto.Enrollment.CreateEnrollmentRequest;
import com.grading.dto.Enrollment.EnrollmentFilter;
import com.grading.dto.Enrollment.EnrollmentOrderBy;
import com.grading.dto.Enrollment.EnrollmentUpdate;
import com.grading.exceptions.UnauthorizedException;
import com.grading.models.Enrollment;
import com.grading.models.enums.Role;
import com.grading.security.Session;
import com.grading.usecase.interfaces.IEnrollmentUseCase;

public class EnrollmentController {

    private final IEnrollmentUseCase _EnrollmentUseCase;
    private final Session _Session;

    public EnrollmentController(IEnrollmentUseCase enrollmentUseCase, Session session) {
        this._EnrollmentUseCase = enrollmentUseCase;
        this._Session = session;
    }

    public Enrollment register(String studentId, String courseId) {
        try {
            if (_Session.isLoggedIn() == false
                    || (_Session.getRole() != Role.ADMINISTRATOR
                            && !(_Session.getRole() == Role.STUDENT && _Session.getUserId().equals(studentId)))) {
                throw new UnauthorizedException("user is not authorized");
            }

            Enrollment enrollment = _EnrollmentUseCase.register(new CreateEnrollmentRequest(studentId, courseId));
            return enrollment;
        } catch (Exception e) {
            throw e;
        }
    }

    public void withdraw(String enrollmentId) {
        try {
            if (_Session.isLoggedIn() == false
                    || (_Session.getRole() != Role.ADMINISTRATOR && _Session.getRole() != Role.STUDENT)) {
                throw new UnauthorizedException("user is not authorized");
            }
            // a student can withdraw only his own enrollment
            Enrollment enrollment = _EnrollmentUseCase.getById(enrollmentId);
            if (_Session.getRole() == Role.STUDENT
                    && !enrollment.getStudentId().toString().equals(_Session.getUserId())) {
                throw new UnauthorizedException("user is not authorized");
            }

            _EnrollmentUseCase.withdraw(enrollmentId);
        } catch (Exception e) {
            throw e;
        }
    }

    public Enrollment getById(String id) {
        try {
            if (_Session.isLoggedIn() == false) {
                throw new UnauthorizedException("user is not authorized");
            }
            // a student can read only his own enrollment
            Enrollment enrollment = _EnrollmentUseCase.getById(id);
            if (_Session.getRole() == Role.STUDENT
                    && !enrollment.getStudentId().toString().equals(_Session.getUserId())) {
                throw new UnauthorizedException("user is not authorized");
            }
            return enrollment;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Enrollment> getAll() {
        try {
            if (_Session.isLoggedIn() == false
                    || (_Session.getRole() != Role.ADMINISTRATOR && _Session.getRole() != Role.INSTRUCTOR)) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Enrollment> enrollments = _EnrollmentUseCase.getAll();
            return enrollments;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Enrollment> getAll(EnrollmentFilter filter, EnrollmentOrderBy orderBy) {
        try {
            if (_Session.isLoggedIn() == false
                    || (_Session.getRole() != Role.ADMINISTRATOR && _Session.getRole() != Role.INSTRUCTOR
                            && !(_Session.getRole() == Role.STUDENT && filter != null
                                    && _Session.getUserId().equals(filter.getStudentId())))) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Enrollment> enrollments = _EnrollmentUseCase.getAll(filter, orderBy);
            return enrollments;
        } catch (Exception e) {
            throw e;
        }
    }

    public Enrollment update(String id, EnrollmentUpdate enrollmentDto) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Enrollment enrollment = _EnrollmentUseCase.update(id, enrollmentDto);
            return enrollment;
        } catch (Exception e) {
            throw e;
        }
    }

    public void delete(String id) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            _EnrollmentUseCase.delete(id);
        } catch (Exception e) {
            throw e;
        }
    }
}
