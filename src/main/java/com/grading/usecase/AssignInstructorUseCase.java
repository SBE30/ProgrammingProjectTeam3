package com.grading.usecase;

import java.util.UUID;

import com.grading.exceptions.NotFoundException;
import com.grading.models.Course;
import com.grading.models.Instructor;
import com.grading.repo.Repository;
import com.grading.usecase.interfaces.IAssignInstructorUseCase;

public class AssignInstructorUseCase implements IAssignInstructorUseCase {

    private final Repository<Course> _CourseRepo;
    private final Repository<Instructor> _InstructorRepo;

    public AssignInstructorUseCase(Repository<Course> courseRepo,
            Repository<Instructor> instructorRepo) {
        this._CourseRepo = courseRepo;
        this._InstructorRepo = instructorRepo;
    }

    @Override
    public void assign(String instructorId, String courseId) {
        Course course = _CourseRepo.getById(courseId);
        if (course == null) {
            throw new NotFoundException("course not found");
        }

        Instructor instructor = _InstructorRepo.getById(instructorId);
        if (instructor == null) {
            throw new NotFoundException("instructor not found");
        }

        course.setInstructorId(UUID.fromString(instructorId));
        _CourseRepo.update(course);
    }

    @Override
    public void unassign(String courseId) {
        Course course = _CourseRepo.getById(courseId);
        if (course == null) {
            throw new NotFoundException("course not found");
        }

        course.setInstructorId(null);
        _CourseRepo.update(course);
    }
}