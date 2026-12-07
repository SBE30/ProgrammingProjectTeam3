package com.grading.usecase.interfaces;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import com.grading.models.Instructor;

public interface IInstructorUseCase {
    public void create(Instructor instructor);
    public Instructor getById(String id);
    public List<Instructor> getAll();
    public List<Instructor> getAll(Predicate<Instructor> filter, Comparator<Instructor> orderBy);
    public void update(Instructor instructor);
    public void delete(String id);
}
