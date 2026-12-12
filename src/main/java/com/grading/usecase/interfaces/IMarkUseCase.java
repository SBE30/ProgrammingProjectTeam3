package com.grading.usecase.interfaces;

import java.util.List;

import com.grading.dto.Mark.CreateMarkRequest;
import com.grading.dto.Mark.MarkFilter;
import com.grading.dto.Mark.MarkOrderBy;
import com.grading.dto.Mark.MarkUpdate;
import com.grading.models.Mark;

public interface IMarkUseCase {
    public void register(CreateMarkRequest requestDto);
    public Mark getById(String id);
    public List<Mark> getAll(String enrollmentId);
    public List<Mark> getAll(String enrollmentId, MarkFilter filter, MarkOrderBy orderBy);
    public void update(String id, MarkUpdate markDto);
    public void delete(String id);
}
