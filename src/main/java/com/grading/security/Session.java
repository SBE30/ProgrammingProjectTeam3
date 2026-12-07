package com.grading.security;

import com.grading.models.User;
import com.grading.models.enums.Role;

public class Session {
    private User currentUser;

    public void setUser(User user){
        currentUser = user;
    }
    
    public User getUser(){
        return currentUser;
    }
    
    public String getUserId(){
        return currentUser.getId();
    }

    public Role getRole(){
        return currentUser.getRole();
    }

    public boolean isLoggedIn(){
        return currentUser != null;
    }

    public void logout(){
        currentUser = null;
    }
}
