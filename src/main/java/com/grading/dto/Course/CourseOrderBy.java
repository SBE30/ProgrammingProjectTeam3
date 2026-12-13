
package com.grading.dto.Course;

public class CourseOrderBy {

    private boolean title;
    private boolean code;
    private boolean creditHours;

    public CourseOrderBy(boolean title, boolean code, boolean creditHours) {
        this.title = title;
        this.code = code;
        this.creditHours = creditHours;
    }

    public boolean isTitle() {
        return title;
    }

    public boolean isCode() {
        return code;
    }

    public boolean isCreditHours() {
        return creditHours;
    }
}
