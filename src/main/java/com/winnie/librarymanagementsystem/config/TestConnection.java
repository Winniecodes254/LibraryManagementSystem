package com.winnie.librarymanagementsystem.config;

import com.winnie.librarymanagementsystem.config.DatabaseConnection;
import java.sql.Connection;

public class TestConnection {

    public static void main(String[] args) {

        Connection connection = DatabaseConnection.getConnection();

        if (connection != null) {
            System.out.println("Library Management System is connected!");
        } else {
            System.out.println("Connection unsuccessful!");
        }
    }
}