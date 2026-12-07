package com.grading.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import com.grading.repo.CsvSerializable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Course implements CsvSerializable {

    public static final int MAX_GRADE = 100;

    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private UUID id;
    private String title;
    private String code;
    private UUID instructorId;
    private Instructor instructor;
    private int creditHours;
    private LocalDate withdrawalDeadline;
    @Setter(AccessLevel.NONE)
    private ArrayList<Project> projects;
    @Setter(AccessLevel.NONE)
    private ArrayList<Assignment> assignments;
    @Setter(AccessLevel.NONE)
    private ArrayList<Exam> exams;
    @Setter(AccessLevel.NONE)
    private ArrayList<Enrollment> enrollments;

    public Course() {
        this.projects = new ArrayList<>();
        this.assignments = new ArrayList<>();
        this.exams = new ArrayList<>();
        this.enrollments = new ArrayList<>();
    }

    public Course(String title, String code, int creditHours, LocalDate withdrawalDeadline) {
        this.id = UUID.randomUUID();
        this.title = title;
        this.code = code;
        this.creditHours = creditHours;
        this.withdrawalDeadline = withdrawalDeadline;
        this.projects = new ArrayList<>();
        this.assignments = new ArrayList<>();
        this.exams = new ArrayList<>();
        this.enrollments = new ArrayList<>();
    }

    @Override
    public String getId() {
        return this.id.toString();
    }

    @Override
    public String[] getHeaders() {
        return new String[]{"id", "title", "code", "instructorId", "creditHours", "withdrawalDeadline"};
    }

    // instructorId is empty in the CSV until an instructor is assigned
    @Override
    public String[] toCsvRow() {
        return new String[]{id.toString(), title, code, instructorId == null ? "" : instructorId.toString(), String.valueOf(creditHours), withdrawalDeadline.toString()};
    }

    @Override
    public void fromCsvRow(String[] row) {
        this.id = UUID.fromString(row[0]);
        this.title = row[1];
        this.code = row[2];
        this.instructorId = row[3].isEmpty() ? null : UUID.fromString(row[3]);
        this.creditHours = Integer.parseInt(row[4]);
        this.withdrawalDeadline = LocalDate.parse(row[5]);
    }

}
