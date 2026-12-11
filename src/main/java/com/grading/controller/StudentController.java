package com.grading.controller;

import java.util.List;

import com.grading.dto.Student.CreateStudentRequest;
import com.grading.dto.Student.StudentFilter;
import com.grading.dto.Student.StudentOrderBy;
import com.grading.dto.Student.StudentUpdate;
import com.grading.exceptions.UnauthorizedException;
import com.grading.models.Student;
import com.grading.models.enums.Role;
import com.grading.security.Session;
import com.grading.usecase.interfaces.IStudentUseCase;

public class StudentController {

    private final IStudentUseCase _StudentUseCase;
    private final Session _Session;

    public StudentController(IStudentUseCase studentUseCase, Session session) {
        this._StudentUseCase = studentUseCase;
        this._Session = session;
    }

    public Student register(CreateStudentRequest request) {

        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }

            Student student = _StudentUseCase.register(request);
            return student;
        } catch (Exception e) {
            throw e;
        }
    }

    public Student getById(String id) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Student student = _StudentUseCase.getById(id);
            return student;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Student> getAll() {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Student> students = _StudentUseCase.getAll();
            return students;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Student> getAll(StudentFilter filter, StudentOrderBy orderBy) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Student> students = _StudentUseCase.getAll(filter, orderBy);
            return students;
        } catch (Exception e) {
            throw e;
        }
    }

    public Student update(String id, StudentUpdate student) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Student students = _StudentUseCase.update(id, student);
            return students;
        } catch (Exception e) {
            throw e;
        }
    }

    public void delete(String id) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            _StudentUseCase.delete(id);
        } catch (Exception e) {
            throw e;
        }
    }

    public Student updateMyProfile(StudentUpdate studentUpdate) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.STUDENT) {
                throw new UnauthorizedException("user is not authorized");
            }
            Student student = _StudentUseCase.update(_Session.getUserId(), studentUpdate);
            return student;
        } catch (Exception e) {
            throw e;
        }
    }
}
