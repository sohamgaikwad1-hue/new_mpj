package com.campus.model;

public class AdminUser extends User {
    public AdminUser(int userId, String name, String username, String password, String email) {
        super(userId, name, username, password, email, Role.ADMIN);
    }

    @Override
    public String getDashboardTitle() {
        return "Administrator Control Panel";
    }
}
