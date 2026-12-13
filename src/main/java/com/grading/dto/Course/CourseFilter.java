
package com.grading.dto.Course;

import java.util.UUID;

public class CourseFilter {

    private String title;
    private String code;
    private UUID instructorId;

    public CourseFilter(String title, String code, UUID instructorId) {
        this.title = title;
        this.code = code;
        this.instructorId = instructorId;
    }

    public String getTitle() {
        return title;
    }

    public String getCode() {
        return code;
    }

    public UUID getInstructorId() {
        return instructorId;
    }
}
