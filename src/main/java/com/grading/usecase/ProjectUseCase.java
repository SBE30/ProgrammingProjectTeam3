package com.grading.usecase;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

import com.grading.config.RepositoryConfig;
import com.grading.dto.Assessment.AssessmentFilter;
import com.grading.dto.Assessment.AssessmentOrderBy;
import com.grading.dto.Assessment.AssessmentUpdate;
import com.grading.dto.Assessment.CreateAssessmentRequest;
import com.grading.exceptions.NotFoundException;
import com.grading.models.Course;
import com.grading.models.Project;
import com.grading.repo.IRepository;
import com.grading.usecase.interfaces.IProjectUseCase;

public class ProjectUseCase implements IProjectUseCase {

    private final IRepository<Project> _Project = RepositoryConfig.projects;
    private final IRepository<Course> _Course = RepositoryConfig.courses;

    @Override
    public Project create(CreateAssessmentRequest request) {
        String courseId = request.getCourseId();
        if (courseId == null || _Course.getById(courseId) == null) {
            throw new NotFoundException("Course", courseId);
        }
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (request.getMaxGrade() <= 0) {
            throw new IllegalArgumentException("Max grade must be greater than 0");
        }

        Project project = new Project(UUID.fromString(courseId), request.getTitle(), request.getMaxGrade());
        _Project.add(project);
        return project;
    }

    @Override
    public Project getById(String id) {
        Project project = _Project.getById(id);
        if (project == null) {
            throw new NotFoundException("Project", id);
        }
        return project;
    }

    @Override
    public List<Project> getAll(String courseId) {
        return getAll(courseId, null, null);
    }

    @Override
    public List<Project> getAll(String courseId, AssessmentFilter filter, AssessmentOrderBy orderBy) {
        if (courseId == null || _Course.getById(courseId) == null) {
            throw new NotFoundException("Course", courseId);
        }

        Comparator<Project> comparator = null;
        Predicate<Project> predicate = a -> a.getCourseId().toString().equals(courseId);

        if (orderBy != null) {
            if (orderBy.isMaxGrade()) {
                comparator = Comparator.comparingInt(Project::getMaxGrade).reversed();
            } else if (orderBy.isMinGrade()) {
                comparator = Comparator.comparingInt(Project::getMaxGrade);
            }
        }

        if (filter != null) {
            if (filter.getMinGrade() != null) {
                predicate = predicate.and(a -> a.getMaxGrade() >= filter.getMinGrade());
            }
            if (filter.getMaxGrade() != null) {
                predicate = predicate.and(a -> a.getMaxGrade() <= filter.getMaxGrade());
            }
        }

        return _Project.getAll(predicate, comparator);
    }

    @Override
    public Project update(String id, AssessmentUpdate updateDto) {
        Project project = _Project.getById(id);
        if (project == null) {
            throw new NotFoundException("Project", id);
        }

        if (updateDto.getTitle() != null && !updateDto.getTitle().isBlank()) {
            project.setTitle(updateDto.getTitle());
        }
        if (updateDto.getMaxGrade() != null) {
            if (updateDto.getMaxGrade() <= 0) {
                throw new IllegalArgumentException("Max grade must be greater than 0");
            }
            project.setMaxGrade(updateDto.getMaxGrade());
        }

        _Project.update(project);
        return project;
    }

    @Override
    public void delete(String id) {
        if (_Project.getById(id) == null) {
            throw new NotFoundException("Project", id);
        }
        ExamUseCase.cascadeDeleteAssessmentMarks(id);
        _Project.delete(id);
    }

}
