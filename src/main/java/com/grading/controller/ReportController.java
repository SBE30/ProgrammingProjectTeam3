package com.grading.controller;

import com.grading.models.enums.*;
import com.grading.exceptions.*;
import com.grading.security.*;
import com.grading.usecase.interfaces.*;
import com.grading.dto.courseStatistics.*;
import com.grading.models.*;
import com.grading.dto.transcript.*;

import java.util.List;
import java.util.function.Supplier;

public class ReportController {

    private final ICourseStatisticsUseCase courseStatisticsUseCase;
    private final ITopStudentsUseCase topStudentsUseCase;
    private final IAtRiskStudentsUseCase atRiskStudentsUseCase;
    private final ITranscriptUseCase transcriptUseCase;
    private final Session session;

    public ReportController(ICourseStatisticsUseCase courseStatisticsUseCase,
                            ITopStudentsUseCase topStudentsUseCase,
                            IAtRiskStudentsUseCase atRiskStudentsUseCase,
                            ITranscriptUseCase transcriptUseCase,
                            Session session) {
        this.courseStatisticsUseCase = courseStatisticsUseCase;
        this.topStudentsUseCase = topStudentsUseCase;
        this.atRiskStudentsUseCase = atRiskStudentsUseCase;
        this.transcriptUseCase = transcriptUseCase;
        this.session = session;
    }

    public CourseStatistics getCourseStatistics(String courseId) {
        return handle("get course statistics", () -> {
            requireRole(Role.ADMINISTRATOR, Role.INSTRUCTOR);
            return courseStatisticsUseCase.getStatistics(courseId);
        });
    }

    public List<Enrollment> getTopStudents(String courseId, int n) {
        return handle("get top students of a course", () -> {
            requireRole(Role.ADMINISTRATOR, Role.INSTRUCTOR);
            return topStudentsUseCase.getTopStudents(courseId, n);
        });
    }

    public List<Student> getTopStudents(int n) {
        return handle("get top students", () -> {
            requireRole(Role.ADMINISTRATOR);
            return topStudentsUseCase.getTopStudents(n);
        });
    }

    public List<Enrollment> getAtRisk(String courseId, double threshold) {
        return handle("get at-risk students of a course", () -> {
            requireRole(Role.ADMINISTRATOR, Role.INSTRUCTOR);
            return atRiskStudentsUseCase.getAtRisk(courseId, threshold);
        });
    }

    public List<Enrollment> getAtRisk(double threshold) {
        return handle("get at-risk students", () -> {
            requireRole(Role.ADMINISTRATOR);
            return atRiskStudentsUseCase.getAtRisk(threshold);
        });
    }

    /** Administrators can read any transcript, students only their own. */
    public Transcript getTranscript(String studentId) {
        return handle("get transcript", () -> {
            requireRole(Role.ADMINISTRATOR, Role.STUDENT);
            if (session.getRole() == Role.STUDENT
                    && !session.getUserId().equals(studentId)) {
                throw new UnauthorizedException("students can only view their own transcript");
            }
            return transcriptUseCase.getTranscript(studentId);
        });
    }

    private void requireRole(Role... allowed) {
        if (!session.isLoggedIn()) {
            throw new UnauthorizedException("user is not logged in");
        }
        if (!List.of(allowed).contains(session.getRole())) {
            throw new UnauthorizedException("user is not authorized");
        }
    }

    private <T> T handle(String action, Supplier<T> work) {
        try {
            return work.get();
        } catch (UnauthorizedException | NotFoundException | IllegalArgumentException e) {
            throw e; // expected problems: the caller shows the message
        } catch (RuntimeException e) {
            throw new RuntimeException("Could not " + action, e);
        }
    }
}