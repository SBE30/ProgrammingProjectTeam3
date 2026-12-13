package com.grading.usecase.interfaces;

import java.util.List;

import com.grading.dto.Assessment.AssessmentFilter;
import com.grading.dto.Assessment.AssessmentOrderBy;
import com.grading.dto.Assessment.AssessmentUpdate;
import com.grading.dto.Assessment.CreateAssessmentRequest;
import com.grading.models.Project;

public interface IProjectUseCase {
    public Project create(CreateAssessmentRequest request);
    public Project getById(String id);
    public List<Project> getAll(String courseId);
    public List<Project> getAll(String courseId, AssessmentFilter filter, AssessmentOrderBy orderBy);
    public Project update(String id, AssessmentUpdate updateDto);
    public void delete(String id);
}
