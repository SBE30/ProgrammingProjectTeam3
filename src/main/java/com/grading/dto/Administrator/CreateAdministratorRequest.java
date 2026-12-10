package com.grading.dto.Administrator;

import lombok.AllArgsConstructor;
import lombok.Getter;

// input data for creating an administrator: AdministratorUseCase maps it to an Administrator
@Getter
@AllArgsConstructor
public class CreateAdministratorRequest {

    private String name;
    private String email;
    private String password;
    private String phone;

}
