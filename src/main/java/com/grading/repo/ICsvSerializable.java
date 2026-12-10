package com.grading.repo;

public interface ICsvSerializable {
    public String getId();
    public String[] getHeaders();
    public String[] toCsvRow();
    public void fromCsvRow(String[] row);
    public void loadRelations();
}
