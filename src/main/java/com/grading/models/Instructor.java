package com.grading.models;

import java.util.ArrayList;

import com.grading.models.enums.Department;
import com.grading.models.enums.Role;
import com.grading.models.enums.Title;

public class Instructor extends User {
    private Title title;
    private Department department;
    private ArrayList<Course> courses;

    public Instructor(String name, String email, String password, String phone,
                      Title title, Department department) {
        super(name, email, password, phone, Role.INSTRUCTOR);
        this.title = title;
        this.department = department;
        this.courses = new ArrayList<>();
    }

    public Title getTitle() {
        return title;
    }

    public Department getDepartment() {
        return department;
    }

    public ArrayList<Course> getCourses() {
        return courses;
    }

    public void setTitle(Title title) {
        this.title = title;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public void setCourses(ArrayList<Course> courses) {
        this.courses = courses;
    }

    @Override
    public Role getRole() {
        return Role.INSTRUCTOR;
    }
}