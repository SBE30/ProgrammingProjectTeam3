package com.grading.usecase.interfaces;

import com.grading.dto.courseStatistics.CourseStatistics;

public interface ICourseStatisticsUseCase {
    public CourseStatistics getStatistics(String courseId);
}
