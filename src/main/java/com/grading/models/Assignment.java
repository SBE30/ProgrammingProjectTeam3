package com.grading.models;

import java.util.UUID;

import com.grading.models.enums.AssessmentType;
import com.grading.repo.ICsvSerializable;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Assignment extends Assessment implements ICsvSerializable {

    public Assignment() {
    }

    public Assignment(UUID courseId, int maxGrade) {
        super(courseId, maxGrade);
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
        return new String[]{"id", "courseId", "maxGrade"};
    }

    @Override
    public String[] toCsvRow() {
        return new String[]{id.toString(), courseId.toString(), String.valueOf(maxGrade)};
    }

    @Override
    public void fromCsvRow(String[] row) {
        this.id = UUID.fromString(row[0]);
        this.courseId = UUID.fromString(row[1]);
        this.maxGrade = Integer.parseInt(row[2]);
    }

    @Override
    public void loadRelations() {
    }

}
