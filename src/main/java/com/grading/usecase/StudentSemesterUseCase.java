package com.grading.usecase;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

import com.grading.config.RepositoryConfig;
import com.grading.config.ServiceConfig;
import com.grading.dto.StudentSemester.CreateStudentSemesterRequest;
import com.grading.dto.StudentSemester.StudentSemesterFilter;
import com.grading.dto.StudentSemester.StudentSemesterOrderBy;
import com.grading.exceptions.NotFoundException;
import com.grading.models.Enrollment;
import com.grading.models.Student;
import com.grading.models.StudentSemester;
import com.grading.repo.IRepository;
import com.grading.usecase.interfaces.IStudentSemesterUseCase;

public class StudentSemesterUseCase implements IStudentSemesterUseCase {

    private final IRepository<StudentSemester> _StudentSemester = RepositoryConfig.semesters;
    private final IRepository<Student> _Student = RepositoryConfig.students;

    @Override
    public StudentSemester create(CreateStudentSemesterRequest request) {
        String studentId = request.getStudentId();

        if (_Student.getById(studentId) == null) {
            throw new NotFoundException("Student", studentId);
        }

        int year = LocalDate.now().getYear();

        // duplicate: same student, same year, same semester
        List<StudentSemester> existing = _StudentSemester.getAll(
                x -> x.getStudentId().toString().equals(studentId)
                        && x.getYear() == year
                        && x.getSemester() == request.getSemester(),
                null);
        if (!existing.isEmpty()) {
            throw new IllegalArgumentException("Semester already registered for this student");
        }

        StudentSemester studentSemester = new StudentSemester(UUID.fromString(studentId), year,
                request.getSemester());

        _StudentSemester.add(studentSemester);
        return studentSemester;
    }

    @Override
    public StudentSemester getById(String id) {
        StudentSemester studentSemester = _StudentSemester.getById(id);
        if (studentSemester == null) {
            throw new NotFoundException("StudentSemester", id);
        }
        return studentSemester;
    }

    @Override
    public List<StudentSemester> getAll() {
        return _StudentSemester.getAll();
    }

    @Override
    public List<StudentSemester> getAll(StudentSemesterFilter filter, StudentSemesterOrderBy orderBy) {

        Comparator<StudentSemester> comparator = null;
        Predicate<StudentSemester> predicate = s -> true;

        if (orderBy != null) {
            if (orderBy.isYear()) {
                comparator = Comparator.comparingInt(StudentSemester::getYear);
            }
            if (orderBy.isGpa()) {
                Comparator<StudentSemester> byGpa = Comparator.comparingDouble(StudentSemester::getGpa).reversed();
                comparator = (comparator == null) ? byGpa : comparator.thenComparing(byGpa);
            }
        }

        if (filter != null) {
            if (filter.getStudentId() != null && !filter.getStudentId().isBlank()) {
                predicate = predicate.and(s -> filter.getStudentId().equals(s.getStudentId().toString()));
            }
            if (filter.getYear() != null) {
                predicate = predicate.and(s -> s.getYear() == filter.getYear());
            }
            if (filter.getSemester() != null) {
                predicate = predicate.and(s -> s.getSemester() == filter.getSemester());
            }
        }

        return _StudentSemester.getAll(predicate, comparator);
    }

    @Override
    public void delete(String id) {
        StudentSemester studentSemester = _StudentSemester.getById(id);
        if (studentSemester == null) {
            throw new NotFoundException("StudentSemester", id);
        }
        String studentId = studentSemester.getStudentId().toString();

        // Cascade delete enrollments & marks belonging to this semester
        List<Enrollment> semEnrollments = RepositoryConfig.enrollments.getAll(
                e -> id.equals(e.getStudentSemesterId().toString()), null);
        Set<String> enrollmentIds = new HashSet<>();
        for (Enrollment e : semEnrollments) {
            enrollmentIds.add(e.getId());
        }
        if (!enrollmentIds.isEmpty()) {
            RepositoryConfig.marks.deleteWhere(m -> enrollmentIds.contains(m.getEnrollmentId().toString()));
            RepositoryConfig.enrollments.deleteWhere(e -> id.equals(e.getStudentSemesterId().toString()));
        }

        _StudentSemester.delete(id);

        if (_Student.getById(studentId) != null) {
            ServiceConfig.gpa.recalculate(studentId);
        }
    }

}
