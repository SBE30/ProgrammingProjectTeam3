package com.grading.models;

import java.util.UUID;

import com.grading.models.enums.Role;
import com.grading.repo.ICsvSerializable;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Administrator extends User implements ICsvSerializable {
    
    public Administrator() {
    }

    public Administrator(String name, String email, String password, String phone) {
        super(name, email, password, phone);
        this.role = Role.ADMINISTRATOR;
    }

    @Override
    public String getId() {
        return this.id.toString();
    }

    @Override
    public String[] getHeaders() {
        return new String[]{"id", "name", "email", "password", "phone", "role"};
    }

    @Override
    public String[] toCsvRow() {
        return new String[]{id.toString(), name, email, password, phone, role.toString()};
    }

    @Override
    public void fromCsvRow(String[] row) {
        this.id = UUID.fromString(row[0]);
        this.name = row[1];
        this.email = row[2];
        this.password = row[3];
        this.phone = row[4];
        this.role = Role.valueOf(row[5]);
    }

  

    @Override
    public void loadRelations() {
    }

}
