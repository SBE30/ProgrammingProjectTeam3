package com.grading.usecase.interfaces;

import java.util.List;

import com.grading.dto.Assessment.AssessmentFilter;
import com.grading.dto.Assessment.AssessmentOrderBy;
import com.grading.dto.Assessment.AssessmentUpdate;
import com.grading.dto.Assessment.CreateAssessmentRequest;
import com.grading.models.Assignment;

public interface IAssignmentUseCase {
    public Assignment create(CreateAssessmentRequest request);
    public Assignment getById(String id);
    public List<Assignment> getAll(String courseId);
    public List<Assignment> getAll(String courseId, AssessmentFilter filter, AssessmentOrderBy orderBy);
    public Assignment update(String id, AssessmentUpdate updateDto);
    public void delete(String id);
}
