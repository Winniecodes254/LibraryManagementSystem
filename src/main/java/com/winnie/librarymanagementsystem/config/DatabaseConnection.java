package com.winnie.librarymanagementsystem.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = System.getenv("LIBRARY_DB_URL");
    private static final String USER = System.getenv("LIBRARY_DB_USER");
    private static final String PASSWORD = System.getenv("LIBRARY_DB_PASSWORD");

    public static Connection getConnection() {

        try {
            if (URL == null || USER == null || PASSWORD == null) {
                throw new SQLException("Database environment variables are missing.");
            }

            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println("Database connected successfully!");

            return connection;

        } catch (SQLException e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
            return null;
        }
    }
}