package com.grading.usecase;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

import com.grading.config.RepositoryConfig;
import com.grading.config.ServiceConfig;
import com.grading.dto.Mark.CreateMarkRequest;
import com.grading.dto.Mark.MarkFilter;
import com.grading.dto.Mark.MarkOrderBy;
import com.grading.dto.Mark.MarkUpdate;
import com.grading.exceptions.InvalidMarkException;
import com.grading.exceptions.NotFoundException;
import com.grading.models.Assessment;
import com.grading.models.Assignment;
import com.grading.models.Enrollment;
import com.grading.models.Exam;
import com.grading.models.Mark;
import com.grading.models.Project;
import com.grading.models.enums.EnrollmentStatus;
import com.grading.repo.IRepository;
import com.grading.services.interfaces.IGpaService;
import com.grading.usecase.interfaces.IMarkUseCase;

public class MarkUseCase implements IMarkUseCase {

    private final IRepository<Mark> _Mark = RepositoryConfig.marks;
    private final IRepository<Enrollment> _Enrollment = RepositoryConfig.enrollments;
    private final IRepository<Exam> _Exam = RepositoryConfig.exams;
    private final IRepository<Assignment> _Assignment = RepositoryConfig.assignments;
    private final IRepository<Project> _Project = RepositoryConfig.projects;
    private final IGpaService _GpaService = ServiceConfig.gpa;

    @Override
    public Mark create(CreateMarkRequest request) {
        String enrollmentId = request.getEnrollmentId();
        String assessmentId = request.getAssessmentId();

        if (_Enrollment.getById(enrollmentId) == null) {
            throw new NotFoundException("Enrollment", enrollmentId);
        }

        Assessment assessment = findAssessment(assessmentId);
        if (assessment == null) {
            throw new NotFoundException("Assessment", assessmentId);
        }
        if (assessment.getType() != request.getAssessmentType()) {
            throw new IllegalArgumentException("Assessment type does not match the assessment");
        }

        // duplicate: this enrollment already has a mark for this assessment
        List<Mark> existing = _Mark.getAll(
                m -> m.getEnrollmentId().toString().equals(enrollmentId)
                        && m.getAssessmentId().toString().equals(assessmentId),
                null);
        if (!existing.isEmpty()) {
            throw new IllegalArgumentException("Mark already exists for this assessment");
        }

        validateGrade(assessment, request.getGrade());

        Mark mark = new Mark(UUID.fromString(enrollmentId), UUID.fromString(assessmentId),
                request.getAssessmentType(), request.getGrade());

        _Mark.add(mark);
        recalculateEnrollmentGrade(enrollmentId);
        return mark;
    }

    @Override
    public Mark getById(String id) {
        Mark mark = _Mark.getById(id);
        if (mark == null) {
            throw new NotFoundException("Mark", id);
        }
        return mark;
    }

    @Override
    public List<Mark> getAll(String enrollmentId) {
        return getAll(enrollmentId, null, null);
    }

    @Override
    public List<Mark> getAll(String enrollmentId, MarkFilter filter, MarkOrderBy orderBy) {
        if (_Enrollment.getById(enrollmentId) == null) {
            throw new NotFoundException("Enrollment", enrollmentId);
        }

        Comparator<Mark> comparator = null;
        Predicate<Mark> predicate = m -> m.getEnrollmentId().toString().equals(enrollmentId);

        if (orderBy != null) {
            if (orderBy.isGrade()) {
                comparator = Comparator.comparingDouble(Mark::getGrade).reversed();
            }
        }

        if (filter != null) {
            if (filter.getAssessmentType() != null) {
                // assessmentType is not saved in the CSV, so we find it from the assessment itself
                predicate = predicate.and(m -> {
                    Assessment a = findAssessment(m.getAssessmentId().toString());
                    return a != null && a.getType() == filter.getAssessmentType();
                });
            }
        }

        return _Mark.getAll(predicate, comparator);
    }

    @Override
    public Mark update(String id, MarkUpdate markDto) {
        Mark mark = _Mark.getById(id);
        if (mark == null) {
            throw new NotFoundException("Mark", id);
        }

        if (markDto.getGrade() != null) {
            Assessment assessment = findAssessment(mark.getAssessmentId().toString());
            if (assessment == null) {
                throw new NotFoundException("Assessment", mark.getAssessmentId().toString());
            }
            validateGrade(assessment, markDto.getGrade());
            mark.setGrade(markDto.getGrade());
        }

        _Mark.update(mark);
        recalculateEnrollmentGrade(mark.getEnrollmentId().toString());
        return mark;
    }

    @Override
    public void delete(String id) {
        Mark mark = _Mark.getById(id);
        if (mark == null) {
            throw new NotFoundException("Mark", id);
        }
        _Mark.delete(id);
        recalculateEnrollmentGrade(mark.getEnrollmentId().toString());
    }

    // grade must be between 0 and the assessment's maxGrade
    private void validateGrade(Assessment assessment, double grade) {
        if (grade < 0 || grade > assessment.getMaxGrade()) {
            throw new InvalidMarkException("Grade must be between 0 and " + assessment.getMaxGrade());
        }
    }

    // a mark can point to an exam, an assignment or a project
    private Assessment findAssessment(String assessmentId) {
        Assessment assessment = _Exam.getById(assessmentId);
        if (assessment == null) {
            assessment = _Assignment.getById(assessmentId);
        }
        if (assessment == null) {
            assessment = _Project.getById(assessmentId);
        }
        return assessment;
    }

    // studentGrade of the enrollment = sum of its marks
    private void recalculateEnrollmentGrade(String enrollmentId) {
        Enrollment enrollment = _Enrollment.getById(enrollmentId);
        if (enrollment == null) {
            return;
        }
        ArrayList<Mark> marks = new ArrayList<>(
                _Mark.getAll(m -> m.getEnrollmentId().toString().equals(enrollmentId), null));
        enrollment.calculateStudentGrade(marks);
        _Enrollment.update(enrollment);

        // a changed mark on a finished course changes the student's GPA
        if (enrollment.getStatus() == EnrollmentStatus.COMPLETED) {
            _GpaService.recalculate(enrollment.getStudentId().toString());
        }
    }

}
