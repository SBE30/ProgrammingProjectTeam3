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
import com.grading.models.Instructor;
import com.grading.repo.IRepository;
import com.grading.usecase.interfaces.IInstructorUseCase;

public class InstructorUseCase implements IInstructorUseCase {

    private final IRepository<Instructor> _Instructor = RepositoryConfig.instructors;

    @Override
    public void create(CreateInstructorRequest request) {
        boolean emailExists = !_Instructor
                .getAll(i -> i.getEmail() != null
                        && i.getEmail().equalsIgnoreCase(request.getEmail()), null)
                .isEmpty();

        if (emailExists) {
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
        Predicate<Instructor> predicate = null;

        if (orderBy != null) {
            if (orderBy.isName()) {
                comparator = Comparator.comparing(Instructor::getName);
            }
        }

        if (filter != null) {
            if (filter.getName() != null && !filter.getName().isBlank()) {
                String name = filter.getName().toLowerCase();
                Predicate<Instructor> p = i -> i.getName() != null && i.getName().toLowerCase().contains(name);
                predicate = (predicate == null) ? p : predicate.and(p);
            }
            if (filter.getEmail() != null && !filter.getEmail().isBlank()) {
                String email = filter.getEmail().toLowerCase();
                Predicate<Instructor> p = i -> i.getEmail() != null && i.getEmail().toLowerCase().contains(email);
                predicate = (predicate == null) ? p : predicate.and(p);
            }
            if (filter.getPhone() != null && !filter.getPhone().isBlank()) {
                Predicate<Instructor> p = i -> filter.getPhone().equals(i.getPhone());
                predicate = (predicate == null) ? p : predicate.and(p);
            }
            if (filter.getTitle() != null) {
                Predicate<Instructor> p = i -> i.getTitle() == filter.getTitle();
                predicate = (predicate == null) ? p : predicate.and(p);
            }
            if (filter.getDepartment() != null) {
                Predicate<Instructor> p = i -> i.getDepartment() == filter.getDepartment();
                predicate = (predicate == null) ? p : predicate.and(p);
            }
        }

        List<Instructor> instructors = _Instructor.getAll(predicate, comparator);
        return instructors;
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
        _Instructor.delete(id);
    }

}