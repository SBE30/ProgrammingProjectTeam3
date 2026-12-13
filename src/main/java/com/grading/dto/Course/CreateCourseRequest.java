
package com.grading.dto.Course;

import java.time.LocalDate;
import java.util.UUID;

import com.grading.models.Instructor;

public class CreateCourseRequest {

    private String title;
    private String code;
    private Instructor instructor;
    private UUID instructorId;
    private int creditHours;
    private LocalDate withdrawalDeadline;

    public CreateCourseRequest(
            String title,
            String code,
            Instructor instructor,
            UUID instructorId,
            int creditHours,
            LocalDate withdrawalDeadline) {

        this.title = title;
        this.code = code;
        this.instructor = instructor;
        this.instructorId = instructorId;
        this.creditHours = creditHours;
        this.withdrawalDeadline = withdrawalDeadline;
    }

    public String getTitle() {
        return title;
    }

    public String getCode() {
        return code;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public UUID getInstructorId() {
        return instructorId;
    }

    public int getCreditHours() {
        return creditHours;
    }

    public LocalDate getWithdrawalDeadline() {
        return withdrawalDeadline;
    }
}
