package com.grading.models;

import java.util.UUID;

import com.grading.config.RepositoryConfig;
import com.grading.models.enums.AssessmentType;
import com.grading.repo.ICsvSerializable;
import com.grading.repo.IRepository;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Mark implements ICsvSerializable {

    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private final IRepository<Enrollment> _Enrollment = RepositoryConfig.enrollments;

    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private final IRepository<Exam> _Exam = RepositoryConfig.exams;
    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private final IRepository<Assignment> _Assignment = RepositoryConfig.assignments;
    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private final IRepository<Project> _Project = RepositoryConfig.projects;

    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private UUID id;
    private UUID enrollmentId;
    private Enrollment enrollment;
    private UUID assessmentId;
    private Assessment assessment;
    private AssessmentType assessmentType;

    private double grade;

    public Mark() {
    }

    public Mark(UUID enrollmentId, UUID assessmentId, AssessmentType assessmentType, double grade) {
        this.id = UUID.randomUUID();
        this.enrollmentId = enrollmentId;
        this.assessmentId = assessmentId;
        this.assessmentType = assessmentType;
        this.grade = grade;
    }

    @Override
    public String getId() {
        return this.id.toString();
    }

    @Override
    public String[] getHeaders() {
        return new String[]{"id", "enrollmentId", "assessmentId", "assessmentType", "grade"};
    }

    @Override
    public String[] toCsvRow() {
        return new String[]{id.toString(), enrollmentId.toString(), assessmentId.toString(), assessmentType.toString(), String.valueOf(grade)};
    }

    @Override
    public void fromCsvRow(String[] row) {
        this.id = UUID.fromString(row[0]);
        this.enrollmentId = UUID.fromString(row[1]);
        this.assessmentId = UUID.fromString(row[2]);
        this.assessmentType = AssessmentType.valueOf(row[3]);
        this.grade = Double.parseDouble(row[4]);
    }

    @Override
    public void loadRelations() {
        this.enrollment = _Enrollment.getById(this.getEnrollmentId().toString());

        switch (assessmentType) {
            case ASSIGNMENT -> this.assessment = _Assignment.getById(assessmentId.toString());
            case EXAM -> this.assessment = _Exam.getById(assessmentId.toString());
            case PROJECT -> this.assessment = _Project.getById(assessmentId.toString());
        }

    }

}
