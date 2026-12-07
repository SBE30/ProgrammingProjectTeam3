package com.grading.usecase.interfaces;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import com.grading.dto.CreateStudentRequest;
import com.grading.models.Student;

public interface IStudentUseCase {
    public void create(CreateStudentRequest request);
    public Student getById(String id);
    public List<Student> getAll();
    public List<Student> getAll(Predicate<Student> filter, Comparator<Student> orderBy);
    public void update(Student student);
    public void delete(String id);
}
