package com.grading.usecase.interfaces;

import java.util.List;

import com.grading.dto.Instructor.CreateInstructorRequest;
import com.grading.dto.Instructor.InstructorFilter;
import com.grading.dto.Instructor.InstructorOrderBy;
import com.grading.dto.Instructor.InstructorUpdate;
import com.grading.models.Instructor;

public interface IInstructorUseCase {
    public void create(CreateInstructorRequest requestDto);
    public Instructor getById(String id);
    public List<Instructor> getAll();
    public List<Instructor> getAll(InstructorFilter filter, InstructorOrderBy orderBy);
    public void update(String id, InstructorUpdate instructorDto);
    public void delete(String id);
}
