package com.grading.usecase.interfaces;

import java.util.List;

import com.grading.dto.StudentSemester.CreateStudentSemesterRequest;
import com.grading.dto.StudentSemester.StudentSemesterFilter;
import com.grading.dto.StudentSemester.StudentSemesterOrderBy;
import com.grading.dto.StudentSemester.StudentSemesterUpdate;
import com.grading.models.StudentSemester;

public interface IStudentSemesterUseCase {
    public void register(CreateStudentSemesterRequest requestDto);
    public StudentSemester getById(String id);
    public List<StudentSemester> getAll();
    public List<StudentSemester> getAll(StudentSemesterFilter filter, StudentSemesterOrderBy orderBy);
    public void update(String id, StudentSemesterUpdate studentSemesterDto);
    public void delete(String id);
}
