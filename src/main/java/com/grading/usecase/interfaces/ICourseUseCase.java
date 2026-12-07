package com.grading.usecase.interfaces;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import com.grading.models.Course;

public interface ICourseUseCase {
    public void create(Course course);
    public Course getById(String id);
    public List<Course> getAll();
    public List<Course> getAll(Predicate<Course> filter, Comparator<Course> orderBy);
    public void update(Course course);
    public void delete(String id);
}
