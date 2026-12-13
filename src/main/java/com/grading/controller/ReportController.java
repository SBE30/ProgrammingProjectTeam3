package com.grading.controller;

import java.util.List;

import com.grading.dto.courseStatistics.CourseStatistics;
import com.grading.dto.transcript.Transcript;
import com.grading.exceptions.UnauthorizedException;
import com.grading.models.Enrollment;
import com.grading.models.Student;
import com.grading.models.enums.Role;
import com.grading.security.Session;
import com.grading.usecase.interfaces.IAtRiskStudentsUseCase;
import com.grading.usecase.interfaces.ICourseStatisticsUseCase;
import com.grading.usecase.interfaces.ITopStudentsUseCase;
import com.grading.usecase.interfaces.ITranscriptUseCase;

public class ReportController {

    private final ICourseStatisticsUseCase _CourseStatisticsUseCase;
    private final ITopStudentsUseCase _TopStudentsUseCase;
    private final IAtRiskStudentsUseCase _AtRiskStudentsUseCase;
    private final ITranscriptUseCase _TranscriptUseCase;
    private final Session _Session;

    public ReportController(ICourseStatisticsUseCase courseStatisticsUseCase,
            ITopStudentsUseCase topStudentsUseCase,
            IAtRiskStudentsUseCase atRiskStudentsUseCase,
            ITranscriptUseCase transcriptUseCase,
            Session session) {
        this._CourseStatisticsUseCase = courseStatisticsUseCase;
        this._TopStudentsUseCase = topStudentsUseCase;
        this._AtRiskStudentsUseCase = atRiskStudentsUseCase;
        this._TranscriptUseCase = transcriptUseCase;
        this._Session = session;
    }

    public CourseStatistics getCourseStatistics(String courseId) {
        try {
            if (_Session.isLoggedIn() == false
                    || (_Session.getRole() != Role.ADMINISTRATOR && _Session.getRole() != Role.INSTRUCTOR)) {
                throw new UnauthorizedException("user is not authorized");
            }
            CourseStatistics statistics = _CourseStatisticsUseCase.getStatistics(courseId);
            return statistics;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Enrollment> getTopStudents(String courseId, int n) {
        try {
            if (_Session.isLoggedIn() == false
                    || (_Session.getRole() != Role.ADMINISTRATOR && _Session.getRole() != Role.INSTRUCTOR)) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Enrollment> enrollments = _TopStudentsUseCase.getTopStudents(courseId, n);
            return enrollments;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Student> getTopStudents(int n) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Student> students = _TopStudentsUseCase.getTopStudents(n);
            return students;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Enrollment> getAtRisk(String courseId, double threshold) {
        try {
            if (_Session.isLoggedIn() == false
                    || (_Session.getRole() != Role.ADMINISTRATOR && _Session.getRole() != Role.INSTRUCTOR)) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Enrollment> enrollments = _AtRiskStudentsUseCase.getAtRisk(courseId, threshold);
            return enrollments;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Enrollment> getAtRisk(double threshold) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Enrollment> enrollments = _AtRiskStudentsUseCase.getAtRisk(threshold);
            return enrollments;
        } catch (Exception e) {
            throw e;
        }
    }

    // administrators can read any transcript, students only their own
    public Transcript getTranscript(String studentId) {
        try {
            if (_Session.isLoggedIn() == false
                    || (_Session.getRole() != Role.ADMINISTRATOR && _Session.getRole() != Role.STUDENT)) {
                throw new UnauthorizedException("user is not authorized");
            }
            if (_Session.getRole() == Role.STUDENT && !_Session.getUserId().equals(studentId)) {
                throw new UnauthorizedException("user is not authorized");
            }
            Transcript transcript = _TranscriptUseCase.getTranscript(studentId);
            return transcript;
        } catch (Exception e) {
            throw e;
        }
    }
}
