package com.grading.models;

import java.util.ArrayList;
import java.util.UUID;

import com.grading.config.RepositoryConfig;
import com.grading.models.enums.Department;
import com.grading.models.enums.Role;
import com.grading.models.enums.Title;
import com.grading.repo.ICsvSerializable;
import com.grading.repo.IRepository;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Instructor extends User implements ICsvSerializable {

    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private final IRepository<Course> _Course = RepositoryConfig.courses;

    private Title title;
    private Department department;
    @Setter(AccessLevel.NONE)
    private ArrayList<Course> courses = new ArrayList<>();

    public Instructor() {
        this.courses = new ArrayList<>();
    }

    public Instructor(String name, String email, String password, String phone, Title title, Department department) {
        super(name, email, password, phone);
        this.role = Role.INSTRUCTOR;
        this.title = title;
        this.department = department;
        this.courses = new ArrayList<>();
    }

    @Override
    public String getId() {
        return this.id.toString();
    }

    @Override
    public String[] getHeaders() {
        return new String[]{"id", "name", "email", "password", "phone", "role", "title", "department"};
    }

    @Override
    public String[] toCsvRow() {
        return new String[]{id.toString(), name, email, password, phone, role.toString(), title.toString(), department.toString()};
    }

    @Override
    public void fromCsvRow(String[] row) {
        this.id = UUID.fromString(row[0]);
        this.name = row[1];
        this.email = row[2];
        this.password = row[3];
        this.phone = row[4];
        this.role = Role.valueOf(row[5]);
        this.title = Title.valueOf(row[6]);
        this.department = Department.valueOf(row[7]);
    }

    @Override
    public void loadRelations() {
        courses.clear();
        courses.addAll(_Course.getAll(x -> x.getInstructorId() != null && x.getInstructorId().toString().equals(this.getId()), null));
    }

}
