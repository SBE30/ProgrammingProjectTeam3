package com.grading.usecase;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import org.mindrot.jbcrypt.BCrypt;

import com.grading.config.RepositoryConfig;
import com.grading.dto.Administrator.AdministratorFilter;
import com.grading.dto.Administrator.AdministratorOrderBy;
import com.grading.dto.Administrator.AdministratorUpdate;
import com.grading.dto.Administrator.CreateAdministratorRequest;
import com.grading.exceptions.NotFoundException;
import com.grading.models.Administrator;
import com.grading.repo.IRepository;
import com.grading.usecase.interfaces.IAdministratorUseCase;

public class AdministratorUseCase implements IAdministratorUseCase {

    private final IRepository<Administrator> _Administrator = RepositoryConfig.admins;

    @Override
    public void create(CreateAdministratorRequest request) {
        if (_Administrator.getFirstBy(Administrator::getEmail, request.getEmail()) != null) {
            throw new IllegalArgumentException("Email already registered");
        }

        String hashedPassword = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt(12));
        Administrator administrator = new Administrator(request.getName(), request.getEmail(), hashedPassword,
                request.getPhone());

        _Administrator.add(administrator);
    }

    @Override
    public Administrator getById(String id) {
        Administrator administrator = _Administrator.getById(id);
        if (administrator == null) {
            throw new NotFoundException("Administrator", id);
        }
        return administrator;
    }

    @Override
    public List<Administrator> getAll() {
        return _Administrator.getAll();
    }

    @Override
    public List<Administrator> getAll(AdministratorFilter filter, AdministratorOrderBy orderBy) {

        Comparator<Administrator> comparator = null;
        Predicate<Administrator> predicate = a -> true;

        if (orderBy != null && orderBy.isName()) {
            comparator = Comparator.comparing(Administrator::getName);
        }

        if (filter != null) {
            if (filter.getName() != null && !filter.getName().isBlank()) {
                String name = filter.getName().toLowerCase();
                predicate = predicate.and(a -> a.getName() != null && a.getName().toLowerCase().contains(name));
            }
            if (filter.getEmail() != null && !filter.getEmail().isBlank()) {
                String email = filter.getEmail().toLowerCase();
                predicate = predicate.and(a -> a.getEmail() != null && a.getEmail().toLowerCase().contains(email));
            }
            if (filter.getPhone() != null && !filter.getPhone().isBlank()) {
                predicate = predicate.and(a -> filter.getPhone().equals(a.getPhone()));
            }
        }

        List<Administrator> administrators = _Administrator.getAll(predicate, comparator);
        return administrators;
    }

    @Override
    public void update(String id, AdministratorUpdate administratorDto) {
        Administrator administrator = _Administrator.getById(id);
        if (administrator == null) {
            throw new NotFoundException("Administrator", id);
        }

        if (administratorDto.getName() != null && !administratorDto.getName().isBlank()) {
            administrator.setName(administratorDto.getName());
        }
        if (administratorDto.getPhone() != null && !administratorDto.getPhone().isBlank()) {
            administrator.setPhone(administratorDto.getPhone());
        }

        _Administrator.update(administrator);
    }

    @Override
    public void delete(String id) {
        Administrator administrator = _Administrator.getById(id);
        if (administrator == null) {
            throw new NotFoundException("Administrator", id);
        }
        _Administrator.delete(id);
    }

}
