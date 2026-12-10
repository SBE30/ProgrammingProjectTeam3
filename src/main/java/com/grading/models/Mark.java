package com.grading.models;

import java.util.UUID;

import com.grading.config.RepositoryConfig;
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
    private UUID id;
    private UUID enrollmentId;
    private Enrollment enrollment;
    // @TODO
    // the program doesnot know which type of assissment is that
    private UUID assessmentId;

    private double grade;

    public Mark() {
    }

    public Mark(UUID enrollmentId, UUID assessmentId, double grade) {
        this.id = UUID.randomUUID();
        this.enrollmentId = enrollmentId;
        this.assessmentId = assessmentId;
        this.grade = grade;
    }

    @Override
    public String getId() {
        return this.id.toString();
    }

    @Override
    public String[] getHeaders() {
        return new String[]{"id", "enrollmentId", "assessmentId", "grade"};
    }

    @Override
    public String[] toCsvRow() {
        return new String[]{id.toString(), enrollmentId.toString(), assessmentId.toString(), String.valueOf(grade)};
    }

    @Override
    public void fromCsvRow(String[] row) {
        this.id = UUID.fromString(row[0]);
        this.enrollmentId = UUID.fromString(row[1]);
        this.assessmentId = UUID.fromString(row[2]);
        this.grade = Double.parseDouble(row[3]);
    }

    @Override
    public void loadRelations() {
        this.enrollment = _Enrollment.getById(this.getEnrollmentId().toString());
    }

}
