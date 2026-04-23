package com.campus.model;

public class FacultyUser extends User {
    public FacultyUser(int userId, String name, String username, String password, String email) {
        super(userId, name, username, password, email, Role.FACULTY);
    }

    @Override
    public String getDashboardTitle() {
        return "Faculty Booking Dashboard";
    }
}
