package com.grading.repo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.grading.fileHandler.CsvFileHandler;

public class Repository<T extends CsvSerializable> implements IRepository {

    private String filePath;
    private Supplier<T> factory;
    CsvFileHandler fileHandler = new CsvFileHandler();

    public Repository(Supplier<T> factory, String filePath) {
        this.filePath = filePath;
        this.factory = factory;
    }


    @Override
    public void add(CsvSerializable item) {
        
    }

    @Override
    public CsvSerializable getById(String id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getById'");
    }

    @Override
    public ArrayList getAll() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAll'");
    }

    @Override
    public ArrayList getAll(Predicate filter, Comparator orderBy) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAll'");
    }

    @Override
    public void update(CsvSerializable item) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'update'");
    }

    @Override
    public void delete(String id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }

}
