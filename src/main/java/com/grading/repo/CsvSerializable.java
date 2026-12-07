package com.grading.repo;

public interface CsvSerializable {
    public String getId();
    public String[] getHeaders();
    public String[] toCsvRow();
    public void fromCsvRow(String[] row);
}
