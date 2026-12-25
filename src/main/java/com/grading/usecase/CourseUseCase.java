package com.grading.usecase;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import com.grading.config.RepositoryConfig;
import com.grading.config.ServiceConfig;
import com.grading.dto.Course.CourseFilter;
import com.grading.dto.Course.CourseOrderBy;
import com.grading.dto.Course.CourseUpdate;
import com.grading.dto.Course.CreateCourseRequest;
import com.grading.exceptions.NotFoundException;
import com.grading.models.Course;
import com.grading.models.Enrollment;
import com.grading.models.enums.EnrollmentStatus;
import com.grading.repo.IRepository;
import com.grading.usecase.interfaces.ICourseUseCase;

public class CourseUseCase implements ICourseUseCase {

    private final IRepository<Course> _Course = RepositoryConfig.courses;

    @Override
    public Course create(CreateCourseRequest request) {
        if (_Course.getFirstBy(Course::getCode, request.getCode()) != null) {
            throw new IllegalArgumentException("Course code already exists");
        }

        Course course = new Course(request.getTitle(), request.getCode(), request.getCreditHours(),
                request.getWithdrawalDeadline());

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

        if (orderBy != null) {
            if (orderBy.isTitle()) {
                comparator = Comparator.comparing(Course::getTitle);
            }
            if (orderBy.isCode()) {
                Comparator<Course> byCode = Comparator.comparing(Course::getCode);
                comparator = (comparator == null) ? byCode : comparator.thenComparing(byCode);
            }
            if (orderBy.isCreditHours()) {
                Comparator<Course> byCreditHours = Comparator.comparingInt(Course::getCreditHours);
                comparator = (comparator == null) ? byCreditHours : comparator.thenComparing(byCreditHours);
            }
        }

        if (filter != null) {
            if (filter.getTitle() != null && !filter.getTitle().isBlank()) {
                String title = filter.getTitle().toLowerCase();
                predicate = predicate.and(c -> c.getTitle() != null && c.getTitle().toLowerCase().contains(title));
            }
            if (filter.getCode() != null && !filter.getCode().isBlank()) {
                predicate = predicate.and(c -> filter.getCode().equalsIgnoreCase(c.getCode()));
            }
            if (filter.getInstructorId() != null && !filter.getInstructorId().isBlank()) {
                predicate = predicate.and(c -> c.getInstructorId() != null
                        && filter.getInstructorId().equals(c.getInstructorId().toString()));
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

        if (courseDto.getTitle() != null && !courseDto.getTitle().isBlank()) {
            course.setTitle(courseDto.getTitle());
        }
        if (courseDto.getCode() != null && !courseDto.getCode().isBlank()
                && !courseDto.getCode().equals(course.getCode())) {
            if (_Course.getFirstBy(Course::getCode, courseDto.getCode()) != null) {
                throw new IllegalArgumentException("Course code already exists");
            }
            course.setCode(courseDto.getCode());
        }
        if (courseDto.getCreditHours() != null) {
            course.setCreditHours(courseDto.getCreditHours());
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

        // Cascade delete: marks -> enrollments -> assessments -> course, then recalculate affected GPAs
        List<Enrollment> courseEnrollments = RepositoryConfig.enrollments.getAll(
                e -> id.equals(e.getCourseId().toString()), null);
        Set<String> enrollmentIds = new HashSet<>();
        Set<String> affectedStudents = new HashSet<>();
        for (Enrollment e : courseEnrollments) {
            enrollmentIds.add(e.getId());
            if (e.getStatus() == EnrollmentStatus.COMPLETED) {
                affectedStudents.add(e.getStudentId().toString());
            }
        }

        if (!enrollmentIds.isEmpty()) {
            RepositoryConfig.marks.deleteWhere(m -> enrollmentIds.contains(m.getEnrollmentId().toString()));
            RepositoryConfig.enrollments.deleteWhere(e -> id.equals(e.getCourseId().toString()));
        }
        RepositoryConfig.exams.deleteWhere(x -> id.equals(x.getCourseId().toString()));
        RepositoryConfig.assignments.deleteWhere(x -> id.equals(x.getCourseId().toString()));
        RepositoryConfig.projects.deleteWhere(x -> id.equals(x.getCourseId().toString()));

        _Course.delete(id);

        for (String studentId : affectedStudents) {
            if (RepositoryConfig.students.getById(studentId) != null) {
                ServiceConfig.gpa.recalculate(studentId);
            }
        }
    }

}
