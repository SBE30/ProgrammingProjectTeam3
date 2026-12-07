package com.grading.usecase.interfaces;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import com.grading.models.Administrator;

public interface IAdministratorUseCase {
    public void create(Administrator administrator);
    public Administrator getById(String id);
    public List<Administrator> getAll();
    public List<Administrator> getAll(Predicate<Administrator> filter, Comparator<Administrator> orderBy);
    public void update(Administrator administrator);
    public void delete(String id);
}
