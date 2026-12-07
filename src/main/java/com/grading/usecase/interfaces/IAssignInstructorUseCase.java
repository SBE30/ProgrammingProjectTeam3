package com.grading.usecase.interfaces;

import com.grading.exceptions.NotFoundException;

public interface IAssignInstructorUseCase {
    public void assign(String instructorId, String courseId) throws NotFoundException;
    public void unassign(String courseId) throws NotFoundException;
}
