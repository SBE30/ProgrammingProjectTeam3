package com.grading.controller;

import java.util.List;

import com.grading.dto.Assessment.AssessmentFilter;
import com.grading.dto.Assessment.AssessmentOrderBy;
import com.grading.dto.Assessment.AssessmentUpdate;
import com.grading.dto.Assessment.CreateAssessmentRequest;
import com.grading.exceptions.UnauthorizedException;
import com.grading.models.Course;
import com.grading.models.Exam;
import com.grading.models.enums.Role;
import com.grading.security.Session;
import com.grading.usecase.interfaces.ICourseUseCase;
import com.grading.usecase.interfaces.IExamUseCase;

public class ExamController {

    private final IExamUseCase _ExamUseCase;
    private final ICourseUseCase _CourseUseCase;
    private final Session _Session;

    public ExamController(IExamUseCase examUseCase,
            ICourseUseCase courseUseCase,
            Session session) {
        this._ExamUseCase = examUseCase;
        this._CourseUseCase = courseUseCase;
        this._Session = session;
    }

    public Exam create(CreateAssessmentRequest request) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR
                    || !instructorTeachesCourse(request.getCourseId())) {
                throw new UnauthorizedException("user is not authorized");
            }

            Exam exam = _ExamUseCase.create(request);
            return exam;
        } catch (Exception e) {
            throw e;
        }
    }

    public Exam getById(String id) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Exam exam = _ExamUseCase.getById(id);
            if (!instructorTeachesCourse(exam.getCourseId().toString())) {
                throw new UnauthorizedException("user is not authorized");
            }
            return exam;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Exam> getAll(String courseId) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR
                    || !instructorTeachesCourse(courseId)) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Exam> exams = _ExamUseCase.getAll(courseId);
            return exams;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Exam> getAll(String courseId, AssessmentFilter filter, AssessmentOrderBy orderBy) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR
                    || !instructorTeachesCourse(courseId)) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Exam> exams = _ExamUseCase.getAll(courseId, filter, orderBy);
            return exams;
        } catch (Exception e) {
            throw e;
        }
    }

    public Exam update(String id, AssessmentUpdate updateDto) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Exam exam = _ExamUseCase.getById(id);
            if (!instructorTeachesCourse(exam.getCourseId().toString())) {
                throw new UnauthorizedException("user is not authorized");
            }

            Exam updatedExam = _ExamUseCase.update(id, updateDto);
            return updatedExam;
        } catch (Exception e) {
            throw e;
        }
    }

    public void delete(String id) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Exam exam = _ExamUseCase.getById(id);
            if (!instructorTeachesCourse(exam.getCourseId().toString())) {
                throw new UnauthorizedException("user is not authorized");
            }
            _ExamUseCase.delete(id);
        } catch (Exception e) {
            throw e;
        }
    }

    // true if the session instructor is the instructor of this course
    private boolean instructorTeachesCourse(String courseId) {
        Course course = _CourseUseCase.getById(courseId);
        return course.getInstructorId() != null
                && course.getInstructorId().toString().equals(_Session.getUserId());
    }
}
