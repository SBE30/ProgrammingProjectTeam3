
package com.grading.usecase;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

import com.grading.config.RepositoryConfig;
import com.grading.dto.Course.CreateCourseRequest;
import com.grading.dto.Course.CourseFilter;
import com.grading.dto.Course.CourseOrderBy;
import com.grading.dto.Course.CourseUpdate;
import com.grading.exceptions.NotFoundException;
import com.grading.models.Course;
import com.grading.repo.IRepository;
import com.grading.usecase.interfaces.ICourseUseCase;

public class CourseUseCase implements ICourseUseCase {

    private final IRepository<Course> _Course = RepositoryConfig.courses;

    @Override
    public Course create(CreateCourseRequest request) {

        Course course = new Course(
                request.getTitle(),
                request.getCode(),
                request.getInstructor(),
                request.getCreditHours(),
                request.getInstructorId(),
                request.getWithdrawalDeadline()
        );

        _Course.add(course);

        return course;
    }

    @Override
    public Course getById(String id) {

        Course course = _Course.getById(id);

        if (course == null) {
            throw new NotFoundException("Course", id);
        }

        return course;
    }

    @Override
    public List<Course> getAll() {
        return _Course.getAll();
    }

    @Override
    public List<Course> getAll(CourseFilter filter, CourseOrderBy orderBy) {

        Comparator<Course> comparator = null;
        Predicate<Course> predicate = c -> true;

        // Sorting
        if (orderBy != null) {

            if (orderBy.isTitle()) {
                comparator = Comparator.comparing(Course::getTitle);
            }

            if (orderBy.isCode()) {
                Comparator<Course> byCode = Comparator.comparing(Course::getCode);

                comparator = (comparator == null)
                        ? byCode
                        : comparator.thenComparing(byCode);
            }

            if (orderBy.isCreditHours()) {
                Comparator<Course> byCreditHours =
                        Comparator.comparingInt(Course::getCredithours);

                comparator = (comparator == null)
                        ? byCreditHours
                        : comparator.thenComparing(byCreditHours);
            }
        }

        // Filtering
        if (filter != null) {

            if (filter.getTitle() != null && !filter.getTitle().isBlank()) {

                String title = filter.getTitle().toLowerCase();

                predicate = predicate.and(c ->
                        c.getTitle() != null &&
                        c.getTitle().toLowerCase().contains(title));
            }

            if (filter.getCode() != null && !filter.getCode().isBlank()) {

                String code = filter.getCode().toLowerCase();

                predicate = predicate.and(c ->
                        c.getCode() != null &&
                        c.getCode().toLowerCase().contains(code));
            }

            if (filter.getInstructorId() != null) {

                predicate = predicate.and(c ->
                        Objects.equals(c.getInstructorId(), filter.getInstructorId()));
            }
        }

        return _Course.getAll(predicate, comparator);
    }

    @Override
    public Course update(String id, CourseUpdate courseDto) {

        Course course = _Course.getById(id);

        if (course == null) {
            throw new NotFoundException("Course", id);
        }

        if (courseDto.getTitle() != null) {
            course.setTitle(courseDto.getTitle());
        }

        if (courseDto.getCode() != null) {
            course.setCode(courseDto.getCode());
        }

        if (courseDto.getInstructor() != null) {
            course.setInstructor(courseDto.getInstructor());
        }

        if (courseDto.getInstructorId() != null) {
            course.setInstructorId(courseDto.getInstructorId());
        }

        if (courseDto.getCreditHours() != null) {
            course.setCredithours(courseDto.getCreditHours());
        }

        if (courseDto.getWithdrawalDeadline() != null) {
            course.setWithdrawalDeadline(courseDto.getWithdrawalDeadline());
        }

        _Course.update(course);

        return course;
    }

    @Override
    public void delete(String id) {

        Course course = _Course.getById(id);

        if (course == null) {
            throw new NotFoundException("Course", id);
        }

        _Course.delete(id);
    }
}
