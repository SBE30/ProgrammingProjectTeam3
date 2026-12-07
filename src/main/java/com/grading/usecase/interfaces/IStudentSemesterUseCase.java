package com.grading.usecase.interfaces;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import com.grading.models.StudentSemester;

public interface IStudentSemesterUseCase {
    public void create(StudentSemester studentSemester);
    public StudentSemester getById(String id);
    public List<StudentSemester> getAll();
    public List<StudentSemester> getAll(Predicate<StudentSemester> filter, Comparator<StudentSemester> orderBy);
    public void update(StudentSemester studentSemester);
    public void delete(String id);
}
