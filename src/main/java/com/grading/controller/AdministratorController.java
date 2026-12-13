package com.grading.controller;

import java.util.List;

import com.grading.dto.Administrator.AdministratorFilter;
import com.grading.dto.Administrator.AdministratorOrderBy;
import com.grading.dto.Administrator.AdministratorUpdate;
import com.grading.dto.Administrator.CreateAdministratorRequest;
import com.grading.exceptions.UnauthorizedException;
import com.grading.models.Administrator;
import com.grading.models.enums.Role;
import com.grading.security.Session;
import com.grading.usecase.interfaces.IAdministratorUseCase;

public class AdministratorController {

    private final IAdministratorUseCase _AdministratorUseCase;
    private final Session _Session;

    public AdministratorController(IAdministratorUseCase administratorUseCase, Session session) {
        this._AdministratorUseCase = administratorUseCase;
        this._Session = session;
    }

    public void create(CreateAdministratorRequest request) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            _AdministratorUseCase.create(request);
        } catch (Exception e) {
            throw e;
        }
    }

    public Administrator getById(String id) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Administrator administrator = _AdministratorUseCase.getById(id);
            return administrator;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Administrator> getAll() {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Administrator> administrators = _AdministratorUseCase.getAll();
            return administrators;
        } catch (Exception e) {
            throw e;
        }
    }

    public List<Administrator> getAll(AdministratorFilter filter, AdministratorOrderBy orderBy) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            List<Administrator> administrators = _AdministratorUseCase.getAll(filter, orderBy);
            return administrators;
        } catch (Exception e) {
            throw e;
        }
    }

    public void update(String id, AdministratorUpdate administrator) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            _AdministratorUseCase.update(id, administrator);
        } catch (Exception e) {
            throw e;
        }
    }

    public void delete(String id) {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            _AdministratorUseCase.delete(id);
        } catch (Exception e) {
            throw e;
        }
    }

    public Administrator getMyProfile() {
        try {
            if (_Session.isLoggedIn() == false || _Session.getRole() != Role.ADMINISTRATOR) {
                throw new UnauthorizedException("user is not authorized");
            }
            Administrator administrator = _AdministratorUseCase.getById(_Session.getUserId());
            return administrator;
        } catch (Exception e) {
            throw e;
        }
    }
}
