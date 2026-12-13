
package com.grading.dto.Course;

import java.time.LocalDate;
import java.util.UUID;

import com.grading.models.Instructor;

public class CourseUpdate {

    private String title;
    private String code;
    private Instructor instructor;
    private UUID instructorId;
    private Integer creditHours;
    private LocalDate withdrawalDeadline;

    public CourseUpdate(
            String title,
            String code,
            Instructor instructor,
            UUID instructorId,
            Integer creditHours,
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

    public Integer getCreditHours() {
        return creditHours;
    }

    public LocalDate getWithdrawalDeadline() {
        return withdrawalDeadline;
    }
}
