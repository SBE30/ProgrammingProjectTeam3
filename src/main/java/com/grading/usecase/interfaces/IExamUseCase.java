package com.grading.usecase.interfaces;

import java.util.List;

import com.grading.dto.Assessment.AssessmentFilter;
import com.grading.dto.Assessment.AssessmentOrderBy;
import com.grading.dto.Assessment.AssessmentUpdate;
import com.grading.dto.Assessment.CreateAssessmentRequest;
import com.grading.models.Exam;

public interface IExamUseCase {
    public Exam create(CreateAssessmentRequest request);
    public Exam getById(String id);
    public List<Exam> getAll(String courseId);
    public List<Exam> getAll(String courseId, AssessmentFilter filter, AssessmentOrderBy orderBy);
    public Exam update(String id, AssessmentUpdate updateDto);
    public void delete(String id);
}
