package com.grading.models;

import java.util.ArrayList;
import java.util.UUID;

import com.grading.config.RepositoryConfig;
import com.grading.models.enums.Department;
import com.grading.models.enums.Role;
import com.grading.repo.ICsvSerializable;
import com.grading.repo.IRepository;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Student extends User implements ICsvSerializable {

    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private final IRepository<StudentSemester> _StudentSemester = RepositoryConfig.semesters;
    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private final IRepository<Enrollment> _Enrollment = RepositoryConfig.enrollments;

    private Department department;
    @Setter(AccessLevel.NONE)
    private UUID paymentCode;
    private double gpa;
    private int creditHours;
    @Setter(AccessLevel.NONE)
    private ArrayList<StudentSemester> studentSemesters = new ArrayList<>();
    @Setter(AccessLevel.NONE)
    private ArrayList<Enrollment> enrollments = new ArrayList<>();

    public Student() {
        this.studentSemesters = new ArrayList<>();
        this.enrollments = new ArrayList<>();
    }

    public Student(String name, String email, String password, String phone, Department department) {
        super(name, email, password, phone);
        this.role = Role.STUDENT;
        this.department = department;
        this.paymentCode = UUID.randomUUID();
        this.studentSemesters = new ArrayList<>();
    }

    @Override
    public String getId() {
        return this.id.toString();
    }

    @Override
    public String[] getHeaders() {
        return new String[]{"id", "name", "email", "password", "phone", "role", "department", "paymentCode", "gpa", "creditHours"};
    }

    @Override
    public String[] toCsvRow() {
        return new String[]{id.toString(), name, email, password, phone, role.toString(), department.toString(), paymentCode.toString(), String.valueOf(gpa), String.valueOf(creditHours)};
    }

    @Override
    public void fromCsvRow(String[] row) {
        this.id = UUID.fromString(row[0]);
        this.name = row[1];
        this.email = row[2];
        this.password = row[3];
        this.phone = row[4];
        this.role = Role.valueOf(row[5]);
        this.department = Department.valueOf(row[6]);
        this.paymentCode = UUID.fromString(row[7]);
        this.gpa = Double.parseDouble(row[8]);
        this.creditHours = Integer.parseInt(row[9]);
    }

    @Override
    public void loadRelations() {
        studentSemesters.clear();
        studentSemesters.addAll(_StudentSemester.getAll(x -> x.getStudentId().toString().equals(getId()), null));
        enrollments.clear();
        enrollments.addAll(_Enrollment.getAll(x->x.getStudentId().toString().equals(getId()),null));
    }

}
