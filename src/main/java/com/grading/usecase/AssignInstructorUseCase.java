
package com.grading.usecase;

import java.util.UUID;

import com.grading.config.RepositoryConfig;
import com.grading.exceptions.NotFoundException;
import com.grading.models.Course;
import com.grading.models.Instructor;
import com.grading.repo.IRepository;
import com.grading.usecase.interfaces.IAssignInstructorUseCase;

public class AssignInstructorUseCase implements IAssignInstructorUseCase {

    private final IRepository<Course> _Course = RepositoryConfig.courses;
    private final IRepository<Instructor> _Instructor = RepositoryConfig.instructors;

    @Override
    public void assignInstructorToCourse(String instructorId, String courseId) {

        Course course = _Course.getById(courseId);

        if (course == null) {
            throw new NotFoundException("Course", courseId);
        }

        Instructor instructor = _Instructor.getById(instructorId);

        if (instructor == null) {
            throw new NotFoundException("Instructor", instructorId);
        }

        course.setInstructorId(UUID.fromString(instructorId));

        _Course.update(course);
    }

    @Override
    public void unassignInstructorFromCourse(String courseId) {

        Course course = _Course.getById(courseId);

        if (course == null) {
            throw new NotFoundException("Course", courseId);
        }

        course.setInstructorId(null);

        _Course.update(course);
    }
}
