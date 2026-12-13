package com.grading.usecase;

import com.grading.config.ServiceConfig;
import com.grading.models.enums.*;
import com.grading.repo.*;
import com.grading.usecase.interfaces.*;
import com.grading.models.*;
import java.util.Collections;
import java.util.DoubleSummaryStatistics;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.grading.dto.courseStatistics.CourseStatistics;
import com.grading.exceptions.*;

public class CourseStatisticsUseCase implements ICourseStatisticsUseCase {

    private final IRepository<Course> courseRepo;
    private final IRepository<Enrollment> enrollmentRepo;

    public CourseStatisticsUseCase(IRepository<Course> courseRepo,
                                   IRepository<Enrollment> enrollmentRepo) {
        this.courseRepo = courseRepo;
        this.enrollmentRepo = enrollmentRepo;
    }

    @Override
    public CourseStatistics getStatistics(String courseId) {
        if (courseRepo.getById(courseId) == null) {
            throw new NotFoundException("Course not found: " + courseId);
        }

        List<Enrollment> enrollments = enrollmentRepo.getAll().stream()
                .filter(e -> String.valueOf(e.getCourseId()).equals(courseId))
                .filter(e -> e.getStatus() != EnrollmentStatus.WITHDRAWN)
                .toList();

        Map<Grade, Integer> distribution = new EnumMap<>(Grade.class);
        for (Grade grade : Grade.values()) {
            distribution.put(grade, 0);
        }

        DoubleSummaryStatistics marks = new DoubleSummaryStatistics();
        int passed = 0;

        for (Enrollment enrollment : enrollments) {
            double mark = enrollment.getStudentGrade();
            marks.accept(mark);

            Grade grade = ServiceConfig.gpa.toGrade(mark);

            distribution.merge(grade, 1, Integer::sum);
            if (grade != Grade.F) {
                passed++;
            }
        }

        int count = enrollments.size();
        boolean empty = count == 0;

        return new CourseStatistics(
                courseId,
                marks.getAverage(),                  // 0 when there are no marks
                empty ? 0 : marks.getMax(),
                empty ? 0 : marks.getMin(),
                empty ? 0 : passed * 100.0 / count,  // percentage, 0 to 100
                count,
                Collections.unmodifiableMap(distribution));
    }
}