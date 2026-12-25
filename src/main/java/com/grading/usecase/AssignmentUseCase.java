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
import com.grading.models.Assignment;
import com.grading.repo.IRepository;
import com.grading.usecase.interfaces.IAssignmentUseCase;

public class AssignmentUseCase implements IAssignmentUseCase {

    private final IRepository<Assignment> _Assignment = RepositoryConfig.assignments;
    private final IRepository<Course> _Course = RepositoryConfig.courses;

    @Override
    public Assignment create(CreateAssessmentRequest request) {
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

        Assignment assignment = new Assignment(UUID.fromString(courseId), request.getTitle(), request.getMaxGrade());
        _Assignment.add(assignment);
        return assignment;
    }

    @Override
    public Assignment getById(String id) {
        Assignment assignment = _Assignment.getById(id);
        if (assignment == null) {
            throw new NotFoundException("Assignment", id);
        }
        return assignment;
    }

    @Override
    public List<Assignment> getAll(String courseId) {
        return getAll(courseId, null, null);
    }

    @Override
    public List<Assignment> getAll(String courseId, AssessmentFilter filter, AssessmentOrderBy orderBy) {
        if (courseId == null || _Course.getById(courseId) == null) {
            throw new NotFoundException("Course", courseId);
        }

        Comparator<Assignment> comparator = null;
        Predicate<Assignment> predicate = a -> a.getCourseId().toString().equals(courseId);

        if (orderBy != null) {
            if (orderBy.isMaxGrade()) {
                comparator = Comparator.comparingInt(Assignment::getMaxGrade).reversed();
            } else if (orderBy.isMinGrade()) {
                comparator = Comparator.comparingInt(Assignment::getMaxGrade);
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

        return _Assignment.getAll(predicate, comparator);
    }

    @Override
    public Assignment update(String id, AssessmentUpdate updateDto) {
        Assignment assignment = _Assignment.getById(id);
        if (assignment == null) {
            throw new NotFoundException("Assignment", id);
        }

        if (updateDto.getTitle() != null && !updateDto.getTitle().isBlank()) {
            assignment.setTitle(updateDto.getTitle());
        }
        if (updateDto.getMaxGrade() != null) {
            if (updateDto.getMaxGrade() <= 0) {
                throw new IllegalArgumentException("Max grade must be greater than 0");
            }
            assignment.setMaxGrade(updateDto.getMaxGrade());
        }

        _Assignment.update(assignment);
        return assignment;
    }

    @Override
    public void delete(String id) {
        if (_Assignment.getById(id) == null) {
            throw new NotFoundException("Assignment", id);
        }
        ExamUseCase.cascadeDeleteAssessmentMarks(id);
        _Assignment.delete(id);
    }

}
