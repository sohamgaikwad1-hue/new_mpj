package com.campus.model;

public abstract class User {
    private int userId;
    private String name;
    private String username;
    private String password;
    private String email;
    private Role role;

    protected User() {
    }

    protected User(int userId, String name, String username, String password, String email, Role role) {
        this.userId = userId;
        this.name = name;
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
    }

    public abstract String getDashboardTitle();

    public boolean canManageFacilities() {
        return role == Role.ADMIN;
    }

    public boolean canBookFacilities() {
        return role == Role.ADMIN || role == Role.FACULTY || role == Role.STUDENT;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
