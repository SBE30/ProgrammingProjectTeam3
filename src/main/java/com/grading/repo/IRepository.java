package com.grading.repo;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public interface IRepository<T extends ICsvSerializable> {

    public void add(T item);

    public T getById(String id);

    public List<T> getAll();

    public List<T> getAll(Predicate<T> filter, Comparator<T> orderBy);

    <V> T getFirstBy(Function<T, V> field, V value);

    <V> List<T> getAllBy(Function<T, V> field, V value); 

    public void update(T item);

    public void delete(String id);

    public int deleteWhere(Predicate<T> filter);
}
