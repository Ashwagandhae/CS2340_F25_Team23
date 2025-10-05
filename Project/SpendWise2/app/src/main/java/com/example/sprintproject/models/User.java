package com.example.sprintproject.models;

public class User {
    private String email;

    public User () {}

    public User (String email, String password) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}

