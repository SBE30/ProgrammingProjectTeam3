package com.grading.controller;

import java.util.List;

import com.grading.dto.Assessment.AssessmentFilter;
import com.grading.dto.Assessment.AssessmentOrderBy;
import com.grading.dto.Assessment.AssessmentUpdate;
import com.grading.dto.Assessment.CreateAssessmentRequest;
import com.grading.exceptions.UnauthorizedException;
import com.grading.models.Course;
import com.grading.models.Assignment;
import com.grading.models.enums.Role;
import com.grading.security.Session;
import com.grading.usecase.interfaces.ICourseUseCase;
import com.grading.usecase.interfaces.IAssignmentUseCase;

public class AssignmentController {

    private final IAssignmentUseCase _AssignmentUseCase;
    private final ICourseUseCase _CourseUseCase;
    private final Session _Session;

    public AssignmentController(IAssignmentUseCase assignmentUseCase,
            ICourseUseCase courseUseCase,
            Session session) {
        this._AssignmentUseCase = assignmentUseCase;
        this._CourseUseCase = courseUseCase;
        this._Session = session;
    }

    public Assignment create(CreateAssessmentRequest request) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR
                    || !instructorTeachesCourse(request.getCourseId())) {
                throw new UnauthorizedException("user is not authorized");
            }

            Assignment assignment = _AssignmentUseCase.create(request);
            return assignment;
        } catch (Exception e) {
            throw e;
        }
    }

    public Assignment getById(String id) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Assignment assignment = _AssignmentUseCase.getById(id);
            if (!instructorTeachesCourse(assignment.getCourseId().toString())) {
                throw new UnauthorizedException("user is not authorized");
            }
            return assignment;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Assignment> getAll(String courseId) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR
                    || !instructorTeachesCourse(courseId)) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Assignment> assignments = _AssignmentUseCase.getAll(courseId);
            return assignments;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Assignment> getAll(String courseId, AssessmentFilter filter, AssessmentOrderBy orderBy) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR
                    || !instructorTeachesCourse(courseId)) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Assignment> assignments = _AssignmentUseCase.getAll(courseId, filter, orderBy);
            return assignments;
        } catch (Exception e) {
            throw e;
        }
    }

    public Assignment update(String id, AssessmentUpdate updateDto) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Assignment assignment = _AssignmentUseCase.getById(id);
            if (!instructorTeachesCourse(assignment.getCourseId().toString())) {
                throw new UnauthorizedException("user is not authorized");
            }

            Assignment updatedAssignment = _AssignmentUseCase.update(id, updateDto);
            return updatedAssignment;
        } catch (Exception e) {
            throw e;
        }
    }

    public void delete(String id) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Assignment assignment = _AssignmentUseCase.getById(id);
            if (!instructorTeachesCourse(assignment.getCourseId().toString())) {
                throw new UnauthorizedException("user is not authorized");
            }
            _AssignmentUseCase.delete(id);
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
