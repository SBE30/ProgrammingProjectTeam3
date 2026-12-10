package com.grading.models;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.grading.config.RepositoryConfig;
import com.grading.models.enums.Semester;
import com.grading.repo.ICsvSerializable;
import com.grading.repo.IRepository;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentSemester implements ICsvSerializable {

    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private final IRepository<Enrollment> _Enrollments = RepositoryConfig.enrollments;
    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private final IRepository<Student> _Student = RepositoryConfig.students;

    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private UUID id;
    private UUID studentId;
    private Student student;
    private int year;
    private Semester semester;
    @Setter(AccessLevel.NONE)
    private List<Enrollment> enrollments = new ArrayList<>();
    private double gpa;
    private int creditHours;

    public StudentSemester() {
        this.enrollments = new ArrayList<>();
    }

    public StudentSemester(UUID studentId, int year, Semester semester) {
        this.id = UUID.randomUUID();
        this.studentId = studentId;
        this.year = year;
        this.semester = semester;
        this.enrollments = new ArrayList<>();
    }

    @Override
    public String getId() {
        return this.id.toString();
    }

    @Override
    public String[] getHeaders() {
        return new String[]{"id", "studentId", "year", "semester", "gpa", "creditHours"};
    }

    @Override
    public String[] toCsvRow() {
        return new String[]{id.toString(), studentId.toString(), String.valueOf(year), semester.toString(), String.valueOf(gpa), String.valueOf(creditHours)};
    }

    @Override
    public void fromCsvRow(String[] row) {
        this.id = UUID.fromString(row[0]);
        this.studentId = UUID.fromString(row[1]);
        this.year = Integer.parseInt(row[2]);
        this.semester = Semester.valueOf(row[3]);
        this.gpa = Double.parseDouble(row[4]);
        this.creditHours = Integer.parseInt(row[5]);
    }

    @Override
    public void loadRelations() {
        this.enrollments.clear();
        this.enrollments.addAll(_Enrollments.getAll(x -> x.getStudentSemesterId().toString().equals(this.getId()), null));

        this.student = _Student.getById(this.studentId.toString());
    }

}
