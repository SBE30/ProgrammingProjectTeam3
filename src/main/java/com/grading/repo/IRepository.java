package com.grading.repo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.function.Predicate;

public interface IRepository<T extends CsvSerializable> {

    public void add(T item);

    public T getById(String id);

    public ArrayList<T> getAll();

    public ArrayList<T> getAll(Predicate<T> filter, Comparator<T> orderBy);

    public void update(T item);

    public void delete(String id);
}
