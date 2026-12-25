package com.taskflow.model;

import com.taskflow.exception.InvalidUserException;

public class User {

    private final String username;
    private String password;
    private UserRole role;


    public User(String username, String password, UserRole role) {
        validateUsername(username);
        validatePassword(password);
        validateRole(role);
        this.username = username;
        this.password = password;
        this.role = role;
    }

    //==================== getters ===================
    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public UserRole getRole() {
        return role;
    }

    //==================== setters ===================
    public void setRole(UserRole role) {
        validateRole(role);
        this.role = role;
    }

    public void setPassword(String password) {
        validatePassword(password);
        this.password = password;
    }

    //==================== validations ===================
    private void validateUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new InvalidUserException("Username cannot be empty.");
        }
    }

    private void validatePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new InvalidUserException("Password cannot be empty.");
        }
    }

    private void validateRole(UserRole role) {
        if (role == null) {
            throw new InvalidUserException("Role cannot be null.");
        }
    }

    // رشته
    @Override
    public String toString() {
        return """
                Username : %s
                Role     : %s
                """.formatted(username, role);
    }
}