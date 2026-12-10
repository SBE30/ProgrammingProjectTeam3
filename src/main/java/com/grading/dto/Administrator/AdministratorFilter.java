package com.grading.dto.Administrator;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AdministratorFilter {

    private String name;
    private String email;
    private String phone;
}
