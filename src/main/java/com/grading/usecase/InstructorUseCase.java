package com.grading.usecase;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import org.mindrot.jbcrypt.BCrypt;

import com.grading.config.RepositoryConfig;
import com.grading.dto.Instructor.CreateInstructorRequest;
import com.grading.dto.Instructor.InstructorFilter;
import com.grading.dto.Instructor.InstructorOrderBy;
import com.grading.dto.Instructor.InstructorUpdate;
import com.grading.exceptions.NotFoundException;
import com.grading.models.Course;
import com.grading.models.Instructor;
import com.grading.repo.IRepository;
import com.grading.usecase.interfaces.IInstructorUseCase;

public class InstructorUseCase implements IInstructorUseCase {

    private final IRepository<Instructor> _Instructor = RepositoryConfig.instructors;

    @Override
    public void create(CreateInstructorRequest request) {
        if (_Instructor.getFirstBy(Instructor::getEmail, request.getEmail()) != null) {
            throw new IllegalArgumentException("Email already registered");
        }

        String hashedPassword = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt(12));
        Instructor instructor = new Instructor(request.getName(), request.getEmail(), hashedPassword,
                request.getPhone(), request.getTitle(), request.getDepartment());

        _Instructor.add(instructor);
    }

    @Override
    public Instructor getById(String id) {
        Instructor instructor = _Instructor.getById(id);
        if (instructor == null) {
            throw new NotFoundException("Instructor", id);
        }
        return instructor;
    }

    @Override
    public List<Instructor> getAll() {
        return _Instructor.getAll();
    }

    @Override
    public List<Instructor> getAll(InstructorFilter filter, InstructorOrderBy orderBy) {

        Comparator<Instructor> comparator = null;
        Predicate<Instructor> predicate = i -> true;

        if (orderBy != null && orderBy.isName()) {
            comparator = Comparator.comparing(Instructor::getName);
        }

        if (filter != null) {
            if (filter.getName() != null && !filter.getName().isBlank()) {
                String name = filter.getName().toLowerCase();
                predicate = predicate.and(i -> i.getName() != null && i.getName().toLowerCase().contains(name));
            }
            if (filter.getEmail() != null && !filter.getEmail().isBlank()) {
                String email = filter.getEmail().toLowerCase();
                predicate = predicate.and(i -> i.getEmail() != null && i.getEmail().toLowerCase().contains(email));
            }
            if (filter.getPhone() != null && !filter.getPhone().isBlank()) {
                predicate = predicate.and(i -> filter.getPhone().equals(i.getPhone()));
            }
            if (filter.getTitle() != null) {
                predicate = predicate.and(i -> i.getTitle() == filter.getTitle());
            }
            if (filter.getDepartment() != null) {
                predicate = predicate.and(i -> i.getDepartment() == filter.getDepartment());
            }
        }

        return _Instructor.getAll(predicate, comparator);
    }

    @Override
    public void update(String id, InstructorUpdate instructorDto) {
        Instructor instructor = _Instructor.getById(id);
        if (instructor == null) {
            throw new NotFoundException("Instructor", id);
        }

        if (instructorDto.getName() != null && !instructorDto.getName().isBlank()) {
            instructor.setName(instructorDto.getName());
        }
        if (instructorDto.getPhone() != null && !instructorDto.getPhone().isBlank()) {
            instructor.setPhone(instructorDto.getPhone());
        }
        if (instructorDto.getTitle() != null) {
            instructor.setTitle(instructorDto.getTitle());
        }
        if (instructorDto.getDepartment() != null) {
            instructor.setDepartment(instructorDto.getDepartment());
        }

        _Instructor.update(instructor);
    }

    @Override
    public void delete(String id) {
        Instructor instructor = _Instructor.getById(id);
        if (instructor == null) {
            throw new NotFoundException("Instructor", id);
        }

        // Unassign instructor from any courses they teach before deleting
        List<Course> taughtCourses = RepositoryConfig.courses.getAll(
                c -> c.getInstructorId() != null && id.equals(c.getInstructorId().toString()), null);
        for (Course c : taughtCourses) {
            c.setInstructorId(null);
            RepositoryConfig.courses.update(c);
        }

        _Instructor.delete(id);
    }

}