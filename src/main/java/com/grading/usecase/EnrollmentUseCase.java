package com.grading.usecase;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

import com.grading.config.RepositoryConfig;
import com.grading.config.ServiceConfig;
import com.grading.dto.Enrollment.CreateEnrollmentRequest;
import com.grading.dto.Enrollment.EnrollmentFilter;
import com.grading.dto.Enrollment.EnrollmentOrderBy;
import com.grading.dto.Enrollment.EnrollmentUpdate;
import com.grading.exceptions.NotFoundException;
import com.grading.exceptions.WithdrawalDeadlinePassedException;
import com.grading.models.Course;
import com.grading.models.Enrollment;
import com.grading.models.Student;
import com.grading.models.StudentSemester;
import com.grading.models.enums.EnrollmentStatus;
import com.grading.models.enums.Semester;
import com.grading.repo.IRepository;
import com.grading.services.interfaces.IGpaService;
import com.grading.usecase.interfaces.IEnrollmentUseCase;

public class EnrollmentUseCase implements IEnrollmentUseCase {

    private final IRepository<Enrollment> _Enrollment = RepositoryConfig.enrollments;
    private final IRepository<Student> _Student = RepositoryConfig.students;
    private final IRepository<Course> _Course = RepositoryConfig.courses;
    private final IRepository<StudentSemester> _StudentSemester = RepositoryConfig.semesters;
    private final IGpaService _GpaService = ServiceConfig.gpa;

    @Override
    public Enrollment register(CreateEnrollmentRequest request) {
        String studentId = request.getStudentId();
        String courseId = request.getCourseId();

        if (_Student.getById(studentId) == null) {
            throw new NotFoundException("Student", studentId);
        }
        if (_Course.getById(courseId) == null) {
            throw new NotFoundException("Course", courseId);
        }

        // duplicate: same student in the same course and not withdrawn
        List<Enrollment> existing = _Enrollment.getAll(
                e -> e.getStudentId().toString().equals(studentId)
                        && e.getCourseId().toString().equals(courseId)
                        && e.getStatus() != EnrollmentStatus.WITHDRAWN,
                null);
        if (!existing.isEmpty()) {
            throw new IllegalArgumentException("Student already registered in this course");
        }

        // find the student's current semester; throw if it does not exist
        LocalDate today = LocalDate.now();
        int year = today.getYear();
        Semester semester = currentSemester(today);

        List<StudentSemester> semesters = _StudentSemester.getAll(
                x -> x.getStudentId().toString().equals(studentId)
                        && x.getYear() == year
                        && x.getSemester() == semester,
                null);

        if (semesters.isEmpty()) {
            throw new NotFoundException("StudentSemester for student " + studentId + " in " + semester + " " + year + " not found");
        }
        StudentSemester studentSemester = semesters.get(0);

        Enrollment enrollment = new Enrollment(UUID.fromString(studentId), UUID.fromString(courseId),
                UUID.fromString(studentSemester.getId()));
        _Enrollment.add(enrollment);
        return enrollment;
    }

    @Override
    public Enrollment getById(String id) {
        Enrollment enrollment = _Enrollment.getById(id);
        if (enrollment == null) {
            throw new NotFoundException("Enrollment", id);
        }
        return enrollment;
    }

    @Override
    public List<Enrollment> getAll() {
        return _Enrollment.getAll();
    }

    @Override
    public List<Enrollment> getAll(EnrollmentFilter filter, EnrollmentOrderBy orderBy) {

        Comparator<Enrollment> comparator = null;
        Predicate<Enrollment> predicate = e -> true;

        if (orderBy != null) {
            if (orderBy.isRegistrationDate()) {
                comparator = Comparator.comparing(Enrollment::getRegistrationDate);
            }
            if (orderBy.isGrade()) {
                Comparator<Enrollment> byGrade = Comparator.comparingDouble(Enrollment::getStudentGrade).reversed();
                comparator = (comparator == null) ? byGrade : comparator.thenComparing(byGrade);
            }
        }

        if (filter != null) {
            if (filter.getStudentId() != null && !filter.getStudentId().isBlank()) {
                predicate = predicate.and(e -> filter.getStudentId().equals(e.getStudentId().toString()));
            }
            if (filter.getCourseId() != null && !filter.getCourseId().isBlank()) {
                predicate = predicate.and(e -> filter.getCourseId().equals(e.getCourseId().toString()));
            }
            if (filter.getStudentSemesterId() != null && !filter.getStudentSemesterId().isBlank()) {
                predicate = predicate
                        .and(e -> filter.getStudentSemesterId().equals(e.getStudentSemesterId().toString()));
            }
            if (filter.getStatus() != null) {
                predicate = predicate.and(e -> e.getStatus() == filter.getStatus());
            }
        }

        return _Enrollment.getAll(predicate, comparator);
    }

    @Override
    public Enrollment update(String id, EnrollmentUpdate enrollmentDto) {
        Enrollment enrollment = _Enrollment.getById(id);
        if (enrollment == null) {
            throw new NotFoundException("Enrollment", id);
        }

        if (enrollmentDto.getStatus() != null) {
            enrollment.setStatus(enrollmentDto.getStatus());
        }

        _Enrollment.update(enrollment);
        // moving to or from COMPLETED changes which courses count in the GPA
        _GpaService.recalculate(enrollment.getStudentId().toString());
        return enrollment;
    }

    @Override
    public void delete(String id) {
        Enrollment enrollment = _Enrollment.getById(id);
        if (enrollment == null) {
            throw new NotFoundException("Enrollment", id);
        }
        RepositoryConfig.marks.deleteWhere(m -> id.equals(m.getEnrollmentId().toString()));
        _Enrollment.delete(id);
        _GpaService.recalculate(enrollment.getStudentId().toString());
    }

    @Override
    public void withdraw(String enrollmentId) {
        Enrollment enrollment = _Enrollment.getById(enrollmentId);
        if (enrollment == null) {
            throw new NotFoundException("Enrollment", enrollmentId);
        }
        if (enrollment.getStatus() != EnrollmentStatus.ACTIVE) {
            throw new IllegalArgumentException("Only active enrollments can be withdrawn");
        }

        Course course = _Course.getById(enrollment.getCourseId().toString());
        if (course == null) {
            throw new NotFoundException("Course", enrollment.getCourseId().toString());
        }
        if (course.getWithdrawalDeadline() != null && LocalDate.now().isAfter(course.getWithdrawalDeadline())) {
            throw new WithdrawalDeadlinePassedException("Withdrawal deadline for course " + course.getCode() + " has passed");
        }

        enrollment.setStatus(EnrollmentStatus.WITHDRAWN);
        _Enrollment.update(enrollment);
    }

    // Feb-Jun = SPRING, Jul-Aug = SUMMER, otherwise FALL
    private Semester currentSemester(LocalDate date) {
        int month = date.getMonthValue();
        if (month >= 2 && month <= 6) {
            return Semester.SPRING;
        }
        if (month == 7 || month == 8) {
            return Semester.SUMMER;
        }
        return Semester.FALL;
    }
}
