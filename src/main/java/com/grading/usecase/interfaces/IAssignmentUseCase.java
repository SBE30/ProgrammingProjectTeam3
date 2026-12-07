package com.grading.usecase.interfaces;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import com.grading.models.Assignment;

public interface IAssignmentUseCase {
    public void create(Assignment assignment);
    public Assignment getById(String id);
    public List<Assignment> getAll(String courseId);
    public List<Assignment> getAll(String courseId, Predicate<Assignment> filter, Comparator<Assignment> orderBy);
    public void update(Assignment assignment);
    public void delete(String id);
}
