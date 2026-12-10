package com.grading.usecase.interfaces;

import java.util.List;

import com.grading.dto.Administrator.AdministratorFilter;
import com.grading.dto.Administrator.AdministratorOrderBy;
import com.grading.dto.Administrator.AdministratorUpdate;
import com.grading.dto.Administrator.CreateAdministratorRequest;
import com.grading.models.Administrator;

public interface IAdministratorUseCase {
    public void create(CreateAdministratorRequest requestDto);
    public Administrator getById(String id);
    public List<Administrator> getAll();
    public List<Administrator> getAll(AdministratorFilter filter, AdministratorOrderBy orderBy);
    public void update(String id, AdministratorUpdate administratorDto);
    public void delete(String id);
}
