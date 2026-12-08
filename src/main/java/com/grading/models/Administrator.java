package com.grading.models;

import com.grading.models.enums.Role;

public class Administrator extends User {

    public Administrator(String name, String email, String password, String phone) {
        super(name, email, password, phone, Role.ADMININSTRATOR);
    }

    @Override
    public Role getRole() {
        return Role.ADMININSTRATOR;
    
    }
}
