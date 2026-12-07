package com.grading.usecase.interfaces;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import com.grading.models.Exam;

public interface IExamUseCase {
    public void create(Exam exam);
    public Exam getById(String id);
    public List<Exam> getAll(String courseId);
    public List<Exam> getAll(String courseId, Predicate<Exam> filter, Comparator<Exam> orderBy);
    public void update(Exam exam);
    public void delete(String id);
}
