package com.grading.usecase.interfaces;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import com.grading.models.Mark;

public interface IMarkUseCase {
    public void create(Mark mark);
    public Mark getById(String id);
    public List<Mark> getAll(String enrollmentId);
    public List<Mark> getAll(String enrollmentId, Predicate<Mark> filter, Comparator<Mark> orderBy);
    public void update(Mark mark);
    public void delete(String id);
}
