package com.grading.controller;

import java.util.List;

import com.grading.dto.Enrollment.CreateEnrollmentRequest;
import com.grading.dto.Student.CreateStudentRequest;
import com.grading.dto.Student.StudentFilter;
import com.grading.dto.Student.StudentOrderBy;
import com.grading.dto.Student.StudentUpdate;
import com.grading.dto.transcript.Transcript;
import com.grading.exceptions.UnauthorizedException;
import com.grading.models.Enrollment;
import com.grading.models.Student;
import com.grading.models.enums.Role;
import com.grading.security.Session;
import com.grading.usecase.interfaces.IEnrollmentUseCase;
import com.grading.usecase.interfaces.IStudentUseCase;
import com.grading.usecase.interfaces.ITranscriptUseCase;

public class StudentController {

    private final IStudentUseCase _StudentUseCase;
    private final IEnrollmentUseCase _EnrollmentUseCase;
    private final ITranscriptUseCase _TranscriptUseCase;
    private final Session _Session;

    public StudentController(IStudentUseCase studentUseCase, IEnrollmentUseCase enrollmentUseCase, ITranscriptUseCase transcriptUseCase, Session session) {
        this._StudentUseCase = studentUseCase;
        this._EnrollmentUseCase = enrollmentUseCase;
        this._TranscriptUseCase = transcriptUseCase;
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

    public List<Enrollment> getMyEnrollments() {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.STUDENT) {
                throw new UnauthorizedException("user is not authorized");
            }
            Student student = _StudentUseCase.getById(_Session.getUserId());
            student.loadRelations();
            return student.getEnrollments();
        } catch (Exception e) {
            throw e;
        }
    }

    public Enrollment registerForCourse(String courseId) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.STUDENT) {
                throw new UnauthorizedException("user is not authorized");
            }
            Enrollment enrollment = _EnrollmentUseCase.register(new CreateEnrollmentRequest(_Session.getUserId().toString(), courseId));
            return enrollment;
        } catch (Exception e) {
            throw e;
        }
    }

    public void withdrawFromCourse(String courseId) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.STUDENT) {
                throw new UnauthorizedException("user is not authorized");
            }
            _EnrollmentUseCase.withdraw(courseId);
        } catch (Exception e) {
            throw e;
        }
    }

    public Transcript getMyTranscript() {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.STUDENT) {
                throw new UnauthorizedException("user is not authorized");
            }
            Transcript transcript = _TranscriptUseCase.getTranscript(_Session.getUserId());
            return transcript;
        } catch (Exception e) {
            throw e;
        }
    }
}
