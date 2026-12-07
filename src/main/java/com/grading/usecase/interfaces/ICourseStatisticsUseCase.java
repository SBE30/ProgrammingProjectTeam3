package com.grading.usecase.interfaces;

import com.grading.models.results.CourseStatistics;

public interface ICourseStatisticsUseCase {
    public CourseStatistics getStatistics(String courseId);
}
