package com.grading.usecase;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import org.mindrot.jbcrypt.BCrypt;

import com.grading.config.RepositoryConfig;
import com.grading.dto.Student.CreateStudentRequest;
import com.grading.dto.Student.StudentFilter;
import com.grading.dto.Student.StudentOrderBy;
import com.grading.dto.Student.StudentUpdate;
import com.grading.exceptions.NotFoundException;
import com.grading.models.Enrollment;
import com.grading.models.Student;
import com.grading.repo.IRepository;
import com.grading.usecase.interfaces.IStudentUseCase;

public class StudentUseCase implements IStudentUseCase {

    private final IRepository<Student> _Student = RepositoryConfig.students;

    @Override
    public Student register(CreateStudentRequest request) {
        if (_Student.getFirstBy(Student::getEmail, request.getEmail()) != null) {
            throw new IllegalArgumentException("Email already registered");
        }

        String hashedPassword = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt(12));
        Student student = new Student(request.getName(), request.getEmail(), hashedPassword, request.getPhone(),
                request.getDepartment());

        _Student.add(student);

        return student;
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
        Predicate<Student> predicate = s -> true;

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
                predicate = predicate.and(s -> s.getDepartment() == filter.getDepartment());
            }
            if (filter.getName() != null && !filter.getName().isBlank()) {
                String name = filter.getName().toLowerCase();
                predicate = predicate.and(s -> s.getName() != null && s.getName().toLowerCase().contains(name));
            }
            if (filter.getPhone() != null && !filter.getPhone().isBlank()) {
                predicate = predicate.and(s -> filter.getPhone().equals(s.getPhone()));
            }
        }

        return _Student.getAll(predicate, comparator);
    }

    @Override
    public Student update(String id, StudentUpdate studentDto) {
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

        return student;
    }

    @Override
    public void delete(String id) {
        Student student = _Student.getById(id);
        if (student == null) {
            throw new NotFoundException("Student", id);
        }

        // Cascade delete: marks -> enrollments -> semesters -> student
        List<Enrollment> studentEnrollments = RepositoryConfig.enrollments.getAll(
                e -> id.equals(e.getStudentId().toString()), null);
        Set<String> enrollmentIds = new HashSet<>();
        for (Enrollment e : studentEnrollments) {
            enrollmentIds.add(e.getId());
        }
        if (!enrollmentIds.isEmpty()) {
            RepositoryConfig.marks.deleteWhere(m -> enrollmentIds.contains(m.getEnrollmentId().toString()));
            RepositoryConfig.enrollments.deleteWhere(e -> id.equals(e.getStudentId().toString()));
        }
        RepositoryConfig.semesters.deleteWhere(s -> id.equals(s.getStudentId().toString()));

        _Student.delete(id);
    }

}
