package com.grading.usecase.interfaces;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import com.grading.models.Project;

public interface IProjectUseCase {
    public void create(Project project);
    public Project getById(String id);
    public List<Project> getAll(String courseId);
    public List<Project> getAll(String courseId, Predicate<Project> filter, Comparator<Project> orderBy);
    public void update(Project project);
    public void delete(String id);
}
