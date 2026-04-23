package com.campus.service;

import com.campus.dao.UserDAO;
import com.campus.model.Role;
import com.campus.model.User;

import java.sql.SQLException;
import java.util.List;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return null;
        }
        return userDAO.login(username.trim(), password.trim());
    }

    public User findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return userDAO.findByEmail(email.trim());
    }

    public boolean changePassword(String email, String newPassword) {
        if (email == null || newPassword == null || email.isBlank() || newPassword.isBlank()) {
            return false;
        }
        return userDAO.updatePasswordByEmail(email.trim(), newPassword.trim());
    }

    public boolean addUser(String name, String username, String password, String email, Role role) throws SQLException {
        if (name == null || username == null || password == null || email == null || role == null
                || name.isBlank() || username.isBlank() || password.isBlank() || email.isBlank()) {
            return false;
        }
        return userDAO.addUser(name, username, password, email, role);
    }

    public List<User> findAllUsers() throws SQLException {
        return userDAO.findAll();
    }
}
