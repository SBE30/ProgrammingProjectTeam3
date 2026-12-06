package com.grading.repo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.grading.fileHandler.CsvFileHandler;

public class Repository<T extends CsvSerializable> implements IRepository<T> {

    private String filePath;
    private Supplier<T> factory;
    CsvFileHandler fileHandler = new CsvFileHandler();

    public Repository(Supplier<T> factory, String filePath) {
        this.filePath = filePath;
        this.factory = factory;
    }

    @Override
    public void add(T item) {
        fileHandler.append(filePath, item.toCsvRow());
    }

    @Override
    public T getById(String id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ArrayList<T> getAll() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ArrayList<T> getAll(Predicate<T> filter, Comparator<T> orderBy) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void update(T item) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void delete(String id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }


  
}
