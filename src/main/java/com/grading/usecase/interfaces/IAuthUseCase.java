package com.grading.usecase.interfaces;

import com.grading.exceptions.InvalidCredentialsException;
import com.grading.security.Session;

public interface IAuthUseCase {

    public Session auth(String email, String password) throws InvalidCredentialsException;

    public void logout();

}
