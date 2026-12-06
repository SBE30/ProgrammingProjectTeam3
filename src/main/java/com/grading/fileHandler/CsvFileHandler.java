package com.grading.fileHandler;
import java.util.List;
import java.util.ArrayList;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.StandardOpenOption;
import java.nio.file.NoSuchFileException;

public class CsvFileHandler {

    private String escape(String value) {

        if (value == null) {
            throw new IllegalArgumentException("Value cannot be null");
        }

        if (value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException("Newlines are not allowed");
        }

        if (value.contains(",") || value.contains("\"")) {
            value = "\"" + value.replace("\"", "\"\"") + "\"";
        }

        return value;
    }

    private String formatRow(String[] row) {

        if (row == null || row.length == 0) {
            throw new IllegalArgumentException(
                    "Row cannot be null or empty");
        }

        String[] result = new String[row.length];

        for (int i = 0; i < row.length; i++) {
            result[i] = escape(row[i]);
        }

        return String.join(",", result);
    }

    private String[] parseLine(String line) {

        if (line == null) {
            throw new IllegalArgumentException("Line cannot be null");
        }

        List<String> fields = new ArrayList<>();
        StringBuilder builder = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    builder.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                fields.add(builder.toString());
                builder.setLength(0);
            } else {
                builder.append(c);
            }
        }
        if (inQuotes) {
            throw new IllegalArgumentException("Unmatched quotes in line: " + line);
        }

        fields.add(builder.toString());

        return fields.toArray(new String[0]);
    }

    public void writeAll(String path, String[] headers, List<String[]> rows) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Invalid file path");
        }

        if (headers == null || headers.length == 0) {
            throw new IllegalArgumentException("Headers cannot be null or empty");
        }

        if (rows == null) {
            throw new IllegalArgumentException("Rows cannot be null");
        }

        StringBuilder content = new StringBuilder();

        content.append(formatRow(headers));
        content.append("\n");

        for (String[] row : rows) {
            if (row == null || row.length != headers.length) {
                throw new IllegalArgumentException(
                        "Invalid number of columns");
            }
            content.append(formatRow(row));
            content.append("\n");
        }

        Path filePath = Path.of(path);

        try {
            Files.writeString(filePath, content.toString());
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write CSV file", e);
        }
    }

    public void append(String path, String[] row) {

        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Invalid file path");
        }

        String formattedRow = formatRow(row);

        Path filePath = Path.of(path);

        try {
            String content = Files.readString(filePath);

            List<String> lines = Files.readAllLines(filePath);

            if (lines.isEmpty() || lines.get(0).isBlank()) {
                throw new IllegalArgumentException("CSV file has no header");
            }

            String[] headers = parseLine(lines.get(0));

            if (row.length != headers.length) {
                throw new IllegalArgumentException("Invalid number of columns");
            }

            String separator = "";

            if (!content.endsWith("\n") && !content.endsWith("\r")) {
                separator = "\n";
            }

            Files.writeString(
                    filePath,
                    separator + formattedRow + "\n",
                    StandardOpenOption.APPEND);

        } catch (IOException e) {
            throw new UncheckedIOException("Failed to append CSV row", e);
        }
    }

    public List<String[]> readAll(String path) {

        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Invalid file path");
        }

        Path filePath = Path.of(path);
        List<String[]> rows = new ArrayList<>();

        try {
            List<String> lines = Files.readAllLines(filePath);

            if (lines.isEmpty() || lines.get(0).isBlank()) {
                throw new IllegalArgumentException("CSV file has no header");
            }

            String[] headers = parseLine(lines.get(0));

            for (int i = 1; i < lines.size(); i++) {

                String[] row = parseLine(lines.get(i));

                if (row.length != headers.length) {
                    throw new IllegalArgumentException(
                            "Invalid number of columns at line " + (i + 1));
                }

                rows.add(row);
            }

            return rows;

        } catch (NoSuchFileException e) {
            return new ArrayList<>();

        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read CSV file", e);
        }
    }
}

    