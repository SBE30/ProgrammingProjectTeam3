package com.grading.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.grading.config.RepositoryConfig;
import com.grading.models.enums.EnrollmentStatus;
import com.grading.repo.ICsvSerializable;
import com.grading.repo.IRepository;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Enrollment implements ICsvSerializable {
    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private final IRepository<Course> _Course = RepositoryConfig.courses;
     @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private final IRepository<StudentSemester> _StudentSemester = RepositoryConfig.semesters;
     @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private final IRepository<Student> _Student = RepositoryConfig.students;
     @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private final IRepository<Mark> _Mark = RepositoryConfig.marks;

    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private UUID id;
    private Course course;
    private UUID courseId;
    private StudentSemester studentSemester;
    private UUID studentSemesterId;
    private Student student;
    private UUID studentId;
    private LocalDate registrationDate;
    private EnrollmentStatus status;
    private List<Mark> marks;
    @Setter(AccessLevel.NONE)
    private double studentGrade;
    
    public Enrollment() {
        this.marks = new ArrayList<>();
    }

    public Enrollment(UUID studentId, UUID courseId, UUID studentSemesterId) {
        this.id = UUID.randomUUID();
        this.studentId = studentId;
        this.courseId = courseId;
        this.studentSemesterId = studentSemesterId;
        this.registrationDate = LocalDate.now();
        this.status = EnrollmentStatus.ACTIVE;
        this.marks = new ArrayList<>();
    }

    // studentGrade is the sum of this enrollment's mark values
    public void calculateStudentGrade(ArrayList<Mark> marks) {
        double total = 0;
        for (Mark mark : marks) {
            total += mark.getGrade();
        }
        this.studentGrade = total;
    }

    @Override
    public String getId() {
        return this.id.toString();
    }

    @Override
    public String[] getHeaders() {
        return new String[]{"id", "courseId", "studentSemesterId", "studentId", "registrationDate", "status", "studentGrade"};
    }

    @Override
    public String[] toCsvRow() {
        return new String[]{id.toString(), courseId.toString(), studentSemesterId.toString(), studentId.toString(), registrationDate.toString(), status.toString(), String.valueOf(studentGrade)};
    }

    @Override
    public void fromCsvRow(String[] row) {
        this.id = UUID.fromString(row[0]);
        this.courseId = UUID.fromString(row[1]);
        this.studentSemesterId = UUID.fromString(row[2]);
        this.studentId = UUID.fromString(row[3]);
        this.registrationDate = LocalDate.parse(row[4]);
        this.status = EnrollmentStatus.valueOf(row[5]);
        this.studentGrade = Double.parseDouble(row[6]);
    }

    @Override
    public void loadRelations() {
        this.course = _Course.getById(this.getCourseId().toString());
        this.student = _Student.getById(this.getStudentId().toString());
        this.studentSemester = _StudentSemester.getById(this.getStudentSemesterId().toString());
       
        marks.clear();
        marks.addAll(_Mark.getAll(x-> x.getEnrollmentId().toString().equals(this.getId()), null));
    }
}
