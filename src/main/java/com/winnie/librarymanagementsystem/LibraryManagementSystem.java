package com.winnie.librarymanagementsystem;

import com.winnie.librarymanagementsystem.view.LoginForm;

public class LibraryManagementSystem {

    public static void main(String[] args) {

        java.awt.EventQueue.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}