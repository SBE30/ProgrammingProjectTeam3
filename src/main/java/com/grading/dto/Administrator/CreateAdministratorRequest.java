package com.grading.dto.Administrator;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

// input data for creating an administrator: AdministratorUseCase maps it to an Administrator
@Getter
@Setter
@AllArgsConstructor
public class CreateAdministratorRequest {

    private String name;
    private String email;
    private String password;
    private String phone;

}
