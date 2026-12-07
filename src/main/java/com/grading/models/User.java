package com.grading.models;
import java.util.UUID;

import com.grading.models.enums.Role;

public abstract class User {
    protected UUID id;
    protected String name;
    protected String email;
    protected String password;
    protected String phone;
    protected Role role;

    // Constructor: id is generated automatically, role comes from the child class
    public User(String name, String email, String password, String phone, Role role) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.role = role;
    }

    // Getters
    public UUID getId();

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getPhone() {
        return phone;
    }

    public Role getRole() {
        return this.role;
    }

    // Setters (no setId and no setRole, same as @Setter(NONE))
    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}


