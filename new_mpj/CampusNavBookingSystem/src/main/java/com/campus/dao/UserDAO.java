package com.campus.dao;

import com.campus.model.AdminUser;
import com.campus.model.FacultyUser;
import com.campus.model.Role;
import com.campus.model.StudentUser;
import com.campus.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.ArrayList;

public class UserDAO {
    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection connection = DBConnection.getConnection()) {
            ensureUsersTable(connection);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, username);
                statement.setString(2, password);
                try (ResultSet rs = statement.executeQuery()) {
                    if (rs.next()) {
                        return mapUser(rs);
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to login user", e);
        }
        return null;
    }

    public User findByEmail(String email) {
        if (email == null) {
            return null;
        }
        String sql = "SELECT * FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection connection = DBConnection.getConnection()) {
            ensureUsersTable(connection);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, email.trim());
                try (ResultSet rs = statement.executeQuery()) {
                    if (rs.next()) {
                        return mapUser(rs);
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to find user by email", e);
        }
        return null;
    }

    public boolean updatePasswordByEmail(String email, String newPassword) {
        if (email == null || newPassword == null || newPassword.isBlank()) {
            return false;
        }
        String sql = "UPDATE users SET password = ? WHERE LOWER(email) = LOWER(?)";
        try (Connection connection = DBConnection.getConnection()) {
            ensureUsersTable(connection);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, newPassword.trim());
                statement.setString(2, email.trim());
                return statement.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to update password", e);
        }
    }

    public boolean addUser(String name, String username, String password, String email, Role role) throws SQLException {
        String sql = "INSERT INTO users (name, username, password, email, role) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection()) {
            ensureUsersTable(connection);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, name.trim());
                statement.setString(2, username.trim());
                statement.setString(3, password.trim());
                statement.setString(4, email.trim());
                statement.setString(5, role.name());
                return statement.executeUpdate() > 0;
            }
        }
    }

    public List<User> findAll() throws SQLException {
        String sql = "SELECT * FROM users ORDER BY role, name";
        List<User> users = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection()) {
            ensureUsersTable(connection);
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    users.add(mapUser(rs));
                }
            }
        }
        return users;
    }

    private void ensureUsersTable(Connection connection) throws SQLException {
        String createSql = "CREATE TABLE IF NOT EXISTS users (" +
                "user_id INT PRIMARY KEY AUTO_INCREMENT, " +
                "name VARCHAR(100) NOT NULL, " +
                "username VARCHAR(50) NOT NULL UNIQUE, " +
                "password VARCHAR(100) NOT NULL, " +
                "email VARCHAR(120) NOT NULL UNIQUE, " +
                "role VARCHAR(20) NOT NULL" +
                ")";
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(createSql);
        }
        seedUserIfMissing(connection, "System Administrator", "admin", "admin123", "admin@campus.local", Role.ADMIN);
        seedUserIfMissing(connection, "Faculty Member", "faculty", "faculty123", "faculty@campus.local", Role.FACULTY);
        seedUserIfMissing(connection, "Student User", "student", "student123", "student@campus.local", Role.STUDENT);
    }

    private void seedUserIfMissing(Connection connection, String name, String username, String password, String email, Role role) throws SQLException {
        String checkSql = "SELECT 1 FROM users WHERE username = ?";
        try (PreparedStatement check = connection.prepareStatement(checkSql)) {
            check.setString(1, username);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }

        String insertSql = "INSERT INTO users (name, username, password, email, role) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement insert = connection.prepareStatement(insertSql)) {
            insert.setString(1, name);
            insert.setString(2, username);
            insert.setString(3, password);
            insert.setString(4, email);
            insert.setString(5, role.name());
            insert.executeUpdate();
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        int userId = rs.getInt("user_id");
        String name = rs.getString("name");
        String username = rs.getString("username");
        String password = rs.getString("password");
        String email = rs.getString("email");
        Role role = Role.valueOf(rs.getString("role"));
        if (role == Role.ADMIN) {
            return new AdminUser(userId, name, username, password, email);
        }
        if (role == Role.FACULTY) {
            return new FacultyUser(userId, name, username, password, email);
        }
        return new StudentUser(userId, name, username, password, email);
    }
}
