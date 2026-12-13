package com.grading.controller;

import java.util.List;

import com.grading.dto.Assessment.AssessmentFilter;
import com.grading.dto.Assessment.AssessmentOrderBy;
import com.grading.dto.Assessment.AssessmentUpdate;
import com.grading.dto.Assessment.CreateAssessmentRequest;
import com.grading.exceptions.UnauthorizedException;
import com.grading.models.Course;
import com.grading.models.Project;
import com.grading.models.enums.Role;
import com.grading.security.Session;
import com.grading.usecase.interfaces.ICourseUseCase;
import com.grading.usecase.interfaces.IProjectUseCase;

public class ProjectController {

    private final IProjectUseCase _ProjectUseCase;
    private final ICourseUseCase _CourseUseCase;
    private final Session _Session;

    public ProjectController(IProjectUseCase projectUseCase,
            ICourseUseCase courseUseCase,
            Session session) {
        this._ProjectUseCase = projectUseCase;
        this._CourseUseCase = courseUseCase;
        this._Session = session;
    }

    public Project create(CreateAssessmentRequest request) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR
                    || !instructorTeachesCourse(request.getCourseId())) {
                throw new UnauthorizedException("user is not authorized");
            }

            Project project = _ProjectUseCase.create(request);
            return project;
        } catch (Exception e) {
            throw e;
        }
    }

    public Project getById(String id) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Project project = _ProjectUseCase.getById(id);
            if (!instructorTeachesCourse(project.getCourseId().toString())) {
                throw new UnauthorizedException("user is not authorized");
            }
            return project;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Project> getAll(String courseId) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR
                    || !instructorTeachesCourse(courseId)) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Project> projects = _ProjectUseCase.getAll(courseId);
            return projects;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Project> getAll(String courseId, AssessmentFilter filter, AssessmentOrderBy orderBy) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR
                    || !instructorTeachesCourse(courseId)) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Project> projects = _ProjectUseCase.getAll(courseId, filter, orderBy);
            return projects;
        } catch (Exception e) {
            throw e;
        }
    }

    public Project update(String id, AssessmentUpdate updateDto) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Project project = _ProjectUseCase.getById(id);
            if (!instructorTeachesCourse(project.getCourseId().toString())) {
                throw new UnauthorizedException("user is not authorized");
            }

            Project updatedProject = _ProjectUseCase.update(id, updateDto);
            return updatedProject;
        } catch (Exception e) {
            throw e;
        }
    }

    public void delete(String id) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.INSTRUCTOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Project project = _ProjectUseCase.getById(id);
            if (!instructorTeachesCourse(project.getCourseId().toString())) {
                throw new UnauthorizedException("user is not authorized");
            }
            _ProjectUseCase.delete(id);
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
