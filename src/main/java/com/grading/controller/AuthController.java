package com.grading.controller;

import com.grading.exceptions.UnauthorizedException;
import com.grading.models.User;
import com.grading.security.Session;
import com.grading.usecase.interfaces.IAuthUseCase;

public class AuthController {

    private final IAuthUseCase _AuthUseCase;
    private final Session _Session;

    public AuthController(IAuthUseCase authUseCase, Session session) {
        this._AuthUseCase = authUseCase;
        this._Session = session;
    }

    // login: no authorization check, anyone can try to log in
    public Session authenticate(String email, String password) {
        try {
            Session session = _AuthUseCase.auth(email, password);
            return session;
        } catch (Exception e) {
            throw e;
        }
    }

    public User getCurrentUser() {
        try {
            if (_Session.isLoggedIn() == false) {
                throw new UnauthorizedException("user is not authorized");
            }
            User user = _Session.getUser();
            return user;
        } catch (Exception e) {
            throw e;
        }
    }

    public void logout() {
        try {
            _AuthUseCase.logout();
        } catch (Exception e) {
            throw e;
        }
    }
}
