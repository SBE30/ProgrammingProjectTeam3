package com.grading.usecase.interfaces;

import java.util.List;

import com.grading.dto.Student.CreateStudentRequest;
import com.grading.dto.Student.StudentFilter;
import com.grading.dto.Student.StudentOrderBy;
import com.grading.dto.Student.StudentUpdate;
import com.grading.models.Student;

public interface IStudentUseCase {
    public Student register(CreateStudentRequest requestDto);
    public Student getById(String id);
    public List<Student> getAll();
    public List<Student> getAll(StudentFilter filter, StudentOrderBy orderBy);
    public Student update(String id,StudentUpdate studentDto);
    public void delete(String id);
}
