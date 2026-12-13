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
public class Assignment extends Assessment implements ICsvSerializable {

    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private final IRepository<Course> _Course = RepositoryConfig.courses;

    public Assignment() {
    }

    public Assignment(UUID courseId, String title, int maxGrade) {
        super(courseId, title, maxGrade);
    }

    @Override
    public AssessmentType getType() {
        return AssessmentType.ASSIGNMENT;
    }

    @Override
    public String getId() {
        return this.id.toString();
    }

    @Override
    public String[] getHeaders() {
        return new String[]{"id", "courseId", "title", "maxGrade"};
    }

    @Override
    public String[] toCsvRow() {
        return new String[]{id.toString(), courseId.toString(), title == null ? "" : title, String.valueOf(maxGrade)};
    }

    @Override
    public void fromCsvRow(String[] row) {
        this.id = UUID.fromString(row[0]);
        this.courseId = UUID.fromString(row[1]);
        this.title = row[2];
        this.maxGrade = Integer.parseInt(row[3]);
    }

    @Override
    public void loadRelations() {
        this.course = _Course.getById(this.courseId.toString());
    }

}
