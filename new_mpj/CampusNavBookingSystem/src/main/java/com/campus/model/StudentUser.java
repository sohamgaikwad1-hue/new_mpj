package com.campus.model;

public class StudentUser extends User {
    public StudentUser(int userId, String name, String username, String password, String email) {
        super(userId, name, username, password, email, Role.STUDENT);
    }

    @Override
    public String getDashboardTitle() {
        return "Student Campus Dashboard";
    }
}
