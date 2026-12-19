package com.grading.usecase;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Predicate;

import com.grading.config.RepositoryConfig;
import com.grading.exceptions.NotFoundException;
import com.grading.models.Course;
import com.grading.models.Enrollment;
import com.grading.models.Instructor;
import com.grading.models.Student;
import com.grading.models.enums.EnrollmentStatus;
import com.grading.repo.IRepository;
import com.grading.usecase.interfaces.IInstructorCoursesUseCase;

public class InstructorCoursesUseCase implements IInstructorCoursesUseCase {

    private final IRepository<Course> _Course = RepositoryConfig.courses;
    private final IRepository<Enrollment> _Enrollment = RepositoryConfig.enrollments;
    private final IRepository<Student> _Student = RepositoryConfig.students;
    private final IRepository<Instructor> _Instructor = RepositoryConfig.instructors;

    @Override
    public List<Course> getCoursesByInstructor(String instructorId) {

        Instructor instructor = _Instructor.getById(instructorId);

        if (instructor == null) {
            throw new NotFoundException("Instructor", instructorId);
        }

        Predicate<Course> predicate = c ->
                Objects.equals(
                        c.getInstructorId(),
                        UUID.fromString(instructorId)
                );

        return _Course.getAll(predicate, null);
    }

    @Override
    public List<Student> getStudentsInCourse(String courseId) {

        Course course = _Course.getById(courseId);

        if (course == null) {
            throw new NotFoundException("Course", courseId);
        }

        // exclude WITHDRAWN students; include both ACTIVE and COMPLETED enrollments
        Predicate<Enrollment> predicate = e ->
                Objects.equals(String.valueOf(e.getCourseId()), courseId)
                && e.getStatus() != EnrollmentStatus.WITHDRAWN;

        List<Enrollment> enrollments =
                _Enrollment.getAll(predicate, null);

        List<Student> students = new ArrayList<>();

        for (Enrollment enrollment : enrollments) {

            Student student = _Student.getById(
                    String.valueOf(enrollment.getStudentId())
            );

            if (student != null) {
                students.add(student);
            }
        }

        return students;
    }
}
