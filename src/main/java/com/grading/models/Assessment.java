package com.grading.models;

import java.util.UUID;

import com.grading.models.enums.AssessmentType;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class Assessment {

    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    protected UUID id;
    protected UUID courseId;
    protected Course course;
    protected String title;
    protected int maxGrade;

    public Assessment() {
    }

    // Constructor: id is generated automatically, the type comes from the child class
    public Assessment(UUID courseId, String title, int maxGrade) {
        this.id = UUID.randomUUID();
        this.courseId = courseId;
        this.title = title;
        this.maxGrade = maxGrade;
    }

    public abstract AssessmentType getType();

}
