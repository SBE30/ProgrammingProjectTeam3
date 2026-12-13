package com.grading.controller;

import java.util.List;

import com.grading.dto.StudentSemester.CreateStudentSemesterRequest;
import com.grading.dto.StudentSemester.StudentSemesterFilter;
import com.grading.dto.StudentSemester.StudentSemesterOrderBy;
import com.grading.exceptions.UnauthorizedException;
import com.grading.models.StudentSemester;
import com.grading.models.enums.Role;
import com.grading.security.Session;
import com.grading.usecase.interfaces.IStudentSemesterUseCase;

public class StudentSemesterController {

    private final IStudentSemesterUseCase _StudentSemesterUseCase;
    private final Session _Session;

    public StudentSemesterController(IStudentSemesterUseCase studentSemesterUseCase, Session session) {
        this._StudentSemesterUseCase = studentSemesterUseCase;
        this._Session = session;
    }

    public StudentSemester create(CreateStudentSemesterRequest request) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            StudentSemester studentSemester = _StudentSemesterUseCase.create(request);
            return studentSemester;
        } catch (Exception e) {
            throw e;
        }
    }

    public StudentSemester getById(String id) {
        try {
            if (_Session.isLoggedIn() == false
                    || (_Session.getRole() != Role.ADMINISTRATOR && _Session.getRole() != Role.STUDENT)) {
                throw new UnauthorizedException("user is not authorized");
            }
            // a student can read only his own semester
            StudentSemester studentSemester = _StudentSemesterUseCase.getById(id);
            if (_Session.getRole() == Role.STUDENT
                    && !studentSemester.getStudentId().toString().equals(_Session.getUserId())) {
                throw new UnauthorizedException("user is not authorized");
            }
            return studentSemester;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<StudentSemester> getAll() {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<StudentSemester> studentSemesters = _StudentSemesterUseCase.getAll();
            return studentSemesters;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<StudentSemester> getAll(StudentSemesterFilter filter, StudentSemesterOrderBy orderBy) {
        try {
            if (_Session.isLoggedIn() == false
                    || (_Session.getRole() != Role.ADMINISTRATOR
                            && !(_Session.getRole() == Role.STUDENT && filter != null
                                    && _Session.getUserId().equals(filter.getStudentId())))) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<StudentSemester> studentSemesters = _StudentSemesterUseCase.getAll(filter, orderBy);
            return studentSemesters;
        } catch (Exception e) {
            throw e;
        }
    }

    public void delete(String id) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            _StudentSemesterUseCase.delete(id);
        } catch (Exception e) {
            throw e;
        }
    }
}
