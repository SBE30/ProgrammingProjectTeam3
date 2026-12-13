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
import com.grading.models.Exam;
import com.grading.repo.IRepository;
import com.grading.usecase.interfaces.IExamUseCase;

public class ExamUseCase implements IExamUseCase {

    private final IRepository<Exam> _Exam = RepositoryConfig.exams;
    private final IRepository<Course> _Course = RepositoryConfig.courses;

    @Override
    public Exam create(CreateAssessmentRequest request) {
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

        Exam exam = new Exam(UUID.fromString(courseId), request.getTitle(), request.getMaxGrade());
        _Exam.add(exam);
        return exam;
    }

    @Override
    public Exam getById(String id) {
        Exam exam = _Exam.getById(id);
        if (exam == null) {
            throw new NotFoundException("Exam", id);
        }
        return exam;
    }

    @Override
    public List<Exam> getAll(String courseId) {
        return getAll(courseId, null, null);
    }

    @Override
    public List<Exam> getAll(String courseId, AssessmentFilter filter, AssessmentOrderBy orderBy) {
        if (courseId == null || _Course.getById(courseId) == null) {
            throw new NotFoundException("Course", courseId);
        }

        Comparator<Exam> comparator = null;
        Predicate<Exam> predicate = a -> a.getCourseId().toString().equals(courseId);

        if (orderBy != null) {
            if (orderBy.isMaxGrade()) {
                comparator = Comparator.comparingInt(Exam::getMaxGrade).reversed();
            } else if (orderBy.isMinGrade()) {
                comparator = Comparator.comparingInt(Exam::getMaxGrade);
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

        return _Exam.getAll(predicate, comparator);
    }

    @Override
    public Exam update(String id, AssessmentUpdate updateDto) {
        Exam exam = _Exam.getById(id);
        if (exam == null) {
            throw new NotFoundException("Exam", id);
        }

        if (updateDto.getTitle() != null && !updateDto.getTitle().isBlank()) {
            exam.setTitle(updateDto.getTitle());
        }
        if (updateDto.getMaxGrade() != null) {
            if (updateDto.getMaxGrade() <= 0) {
                throw new IllegalArgumentException("Max grade must be greater than 0");
            }
            exam.setMaxGrade(updateDto.getMaxGrade());
        }

        _Exam.update(exam);
        return exam;
    }

    @Override
    public void delete(String id) {
        if (_Exam.getById(id) == null) {
            throw new NotFoundException("Exam", id);
        }
        _Exam.delete(id);
    }

}
