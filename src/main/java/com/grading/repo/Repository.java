package com.grading.repo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.grading.exceptions.NotFoundException;
import com.grading.fileHandler.CsvFileHandler;

public class Repository<T extends ICsvSerializable> implements IRepository<T> {

    private final String filePath;
    private final Supplier<T> factory;
    private final String[] headers;
    private final CsvFileHandler fileHandler = new CsvFileHandler();

    public Repository(String filePath, Supplier<T> factory) {
        this.filePath = filePath;
        this.factory = factory;
        this.headers = factory.get().getHeaders();
    }

    @Override
    public void add(T item) {
        if (!Files.exists(Path.of(filePath))) {
            fileHandler.writeAll(filePath, headers, new ArrayList<>());
        }
        fileHandler.append(filePath, item.toCsvRow());
    }

    @Override
    public T getById(String id) {
        List<String[]> table = fileHandler.readAll(filePath);

        for (String[] row : table) {
            if (row[0].equals(id)) {
                T item = factory.get();
                item.fromCsvRow(row);
                return item;
            }
        }
        return null;
    }

    @Override
    public List<T> getAll() {
        List<String[]> table = fileHandler.readAll(filePath);
        List<T> data = new ArrayList<>();

        for (String[] row : table) {
            T item = factory.get();
            item.fromCsvRow(row);
            data.add(item);
        }

        return data;
    }

    @Override
    public List<T> getAll(Predicate<T> filter, Comparator<T> orderBy) {
        List<T> data = getAll();

        if (filter != null) {
            data.removeIf(item -> !filter.test(item));
        }
        if (orderBy != null) {
            data.sort(orderBy);
        }
        return data;
    }

    @Override
    public <V> List<T> getAllBy(Function<T, V> field, V value) {
        return getAll(item -> Objects.equals(field.apply(item), value), null);
    }

    @Override
    public <V> T getFirstBy(Function<T, V> field, V value) {
        List<T> result = getAllBy(field, value);
        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public void update(T updatedItem) {
        List<String[]> table = fileHandler.readAll(filePath);
        boolean found = false;

        for (int i = 0; i < table.size(); i++) {
            if (table.get(i)[0].equals(updatedItem.getId())) {
                table.set(i, updatedItem.toCsvRow());
                found = true;
                break;
            }
        }

        if (found) {
            fileHandler.writeAll(filePath, headers, table);
        } else {
            throw new NotFoundException("This Item was not found");
        }
    }

    @Override
    public void delete(String id) {
        List<String[]> table = fileHandler.readAll(filePath);
        boolean found = false;
        for (int i = 0; i < table.size(); i++) {
            if (table.get(i)[0].equals(id)) {
                table.remove(i);
                found = true;
                break;
            }
        }
        if (found) {
            fileHandler.writeAll(filePath, headers, table);
        } else {
            throw new NotFoundException("Id " + id + " was not found");
        }
    }

    @Override
    public int deleteWhere(Predicate<T> filter) {
        if (filter == null) {
            return 0;
        }
        List<T> data = getAll();
        int before = data.size();
        data.removeIf(filter);
        int removed = before - data.size();
        if (removed > 0) {
            List<String[]> rows = new ArrayList<>(data.size());
            for (T item : data) {
                rows.add(item.toCsvRow());
            }
            fileHandler.writeAll(filePath, headers, rows);
        }
        return removed;
    }

}
