package com.grading.models;

import java.util.UUID;

import com.grading.models.enums.Role;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class User {

    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    protected UUID id;
    protected String name;
    protected String email;
    protected String password;
    protected String phone;
    @Setter(AccessLevel.NONE)
    protected Role role;

    public User() {
    }

    // Constructor: id is generated automatically, role comes from the child class
    public User(String name, String email, String password, String phone) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
    }

    public String getId(){
        return id.toString();
    }

}
