package com.grading.usecase;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import org.mindrot.jbcrypt.BCrypt;

import com.grading.config.RepositoryConfig;
import com.grading.dto.Student.CreateStudentRequest;
import com.grading.dto.Student.StudentFilter;
import com.grading.dto.Student.StudentOrderBy;
import com.grading.dto.Student.StudentUpdate;
import com.grading.exceptions.NotFoundException;
import com.grading.models.Student;
import com.grading.repo.IRepository;
import com.grading.usecase.interfaces.IStudentUseCase;

public class StudentUseCase implements IStudentUseCase {

    private final IRepository<Student> _Student = RepositoryConfig.students;

    @Override
    public void register(CreateStudentRequest request) {
        String hashedPassword = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt(12));
        Student student = new Student(request.getName(), request.getEmail(), hashedPassword, request.getPhone(), request.getDepartment());

        boolean emailExists = !RepositoryConfig.students
                .getAll(s -> s.getEmail() != null
                        && s.getEmail().equalsIgnoreCase(student.getEmail()), null)
                .isEmpty();

        if (emailExists) {
            throw new IllegalArgumentException("Email already registered");
        }

        _Student.add(student);
    }

    @Override
    public Student getById(String id) {
        Student student = _Student.getById(id);
        if (student == null) {
            throw new NotFoundException("Student", id);
        }
        return student;
    }

    @Override
    public List<Student> getAll() {
        return _Student.getAll();
    }

    @Override
    public List<Student> getAll(StudentFilter filter, StudentOrderBy orderBy) {

        Comparator<Student> comparator = null;
        Predicate<Student> predicate = null;

        if (orderBy != null) {
            if (orderBy.isGpa()) {
                comparator = Comparator.comparing(Student::getGpa).reversed();
            }
            if (orderBy.isName()) {
                Comparator<Student> byName = Comparator.comparing(Student::getName);
                comparator = (comparator == null) ? byName : comparator.thenComparing(byName);
            }
        }

        if (filter != null) {
            if (filter.getDepartment() != null) {
                Predicate<Student> p = s -> s.getDepartment() == filter.getDepartment();
                predicate = (predicate == null) ? p : predicate.and(p);
            }
            if (filter.getName() != null && !filter.getName().isBlank()) {
                String name = filter.getName().toLowerCase();
                Predicate<Student> p = s -> s.getName() != null && s.getName().toLowerCase().contains(name);
                predicate = (predicate == null) ? p : predicate.and(p);
            }
            if (filter.getPhone() != null && !filter.getPhone().isBlank()) {
                Predicate<Student> p = s -> filter.getPhone().equals(s.getPhone());
                predicate = (predicate == null) ? p : predicate.and(p);
            }
        }

        List<Student> students = _Student.getAll(predicate, comparator);
        return students;
    }

    @Override
    public void update(String id, StudentUpdate studentDto) {
        Student student = _Student.getById(id);
        if (student == null) {
            throw new NotFoundException("Student", id);
        }

        if (studentDto.getName() != null) {
            student.setName(studentDto.getName());
        }
        if (studentDto.getPhone() != null) {
            student.setPhone(studentDto.getPhone());
        }
        if (studentDto.getDepartment() != null) {
            student.setDepartment(studentDto.getDepartment());
        }

        _Student.update(student);
    }

    @Override
    public void delete(String id) {
        Student student = _Student.getById(id);
        if (student == null) {
            throw new NotFoundException("Student", id);
        }
        _Student.delete(id);
    }

}
