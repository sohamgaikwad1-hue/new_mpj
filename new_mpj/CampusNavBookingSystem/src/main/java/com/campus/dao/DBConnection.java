package com.campus.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = valueOrDefault(
            System.getenv("CAMPUS_DB_URL"),
            "jdbc:mysql://localhost:3306/campusdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
    );
    private static final String USERNAME = valueOrDefault(System.getenv("CAMPUS_DB_USER"), "root");
    private static final String PASSWORD = System.getenv("CAMPUS_DB_PASSWORD");

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found. Add mysql-connector-j to the project.", e);
        }
    }

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        if (PASSWORD != null) {
            return DriverManager.getConnection(URL, USERNAME, PASSWORD);
        }

        SQLException lastException = null;
        for (String password : new String[]{"root", "soham105", ""}) {
            try {
                return DriverManager.getConnection(URL, USERNAME, password);
            } catch (SQLException e) {
                lastException = e;
            }
        }
        throw lastException;
    }

    private static String valueOrDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
