package com.grading.models;

import java.util.ArrayList;
import java.util.UUID;

import com.grading.models.enums.Department;
import com.grading.models.enums.Role;
import com.grading.models.enums.Semester;

public class Student extends User {
    private Department department;
    private UUID paymentCode;
    private ArrayList<Semester> semesters;
    private double gpa;
    private int creditHours;

    public Student(String name, String email, String password, String phone,
                   Department department) {
        super(name, email, password, phone, Role.STUDENT);
        this.department = department;
        this.paymentCode = UUID.randomUUID();
        this.semesters = new ArrayList<>();
        this.gpa = 0.0;
        this.creditHours = 0;
    }

    public Department getDepartment() {
        return department;
    }

    public UUID getPaymentCode() {
        return paymentCode;
    }

    public ArrayList<Semester> getStudentSemesters() {
        return semesters;
    }

    public double getGpa() {
        return gpa;
    }

    public int getCreditHours() {
        return creditHours;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public void setPaymentCode(UUID paymentCode) {
        this.paymentCode = paymentCode;
    }

    public void setStudentSemesters(ArrayList<Semester> studentSemesters) {
        this.semesters = studentSemesters;
    }

    public void setGpa(double gpa) {
        this.gpa = gpa;
    }

    public void setCreditHours(int creditHours) {
        this.creditHours = creditHours;
    }

    @Override
    public Role getRole() {
        return Role.STUDENT;
    }
}