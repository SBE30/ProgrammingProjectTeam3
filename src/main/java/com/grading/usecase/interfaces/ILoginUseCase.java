package com.grading.usecase.interfaces;

import com.grading.exceptions.InvalidCredentialsException;
import com.grading.security.Session;

public interface ILoginUseCase {
    public Session execute(String email, String password) throws InvalidCredentialsException;
}
