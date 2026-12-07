package com.winnie.librarymanagementsystem.view;

import com.winnie.librarymanagementsystem.service.AuthService;
import com.winnie.librarymanagementsystem.service.ActivityLogService;
import javax.swing.*;
import java.awt.*;

public class ChangePasswordForm extends JFrame {

    private final String adminUsername;
    private final AuthService authService = new AuthService();

    private final Color NAVY = new Color(19, 25, 45);
    private final Color PURPLE = new Color(124, 92, 255);

    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;

    public ChangePasswordForm(String adminUsername) {

        this.adminUsername = adminUsername;

        setTitle("Change Administrator Password");
        setSize(550, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setLayout(null);

        JLabel heading = new JLabel("Change Password");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 27));
        heading.setForeground(NAVY);
        heading.setBounds(100, 30, 350, 40);

        JLabel currentLabel = new JLabel("Current Password");
        currentLabel.setBounds(70, 100, 350, 25);

        currentPasswordField = new JPasswordField();
        currentPasswordField.setBounds(70, 130, 390, 38);

        JLabel newLabel = new JLabel("New Password");
        newLabel.setBounds(70, 185, 350, 25);

        newPasswordField = new JPasswordField();
        newPasswordField.setBounds(70, 215, 390, 38);

        JLabel confirmLabel = new JLabel("Confirm New Password");
        confirmLabel.setBounds(70, 270, 350, 25);

        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setBounds(70, 300, 390, 38);

        JButton changeButton = new JButton("CHANGE PASSWORD");
        changeButton.setBounds(70, 365, 390, 42);
        changeButton.setBackground(PURPLE);
        changeButton.setForeground(Color.WHITE);
        changeButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        changeButton.setFocusPainted(false);

        JButton backButton = new JButton("Back to Dashboard");
        backButton.setBounds(70, 415, 390, 30);
        backButton.setBorderPainted(false);
        backButton.setBackground(Color.WHITE);
        backButton.setForeground(NAVY);

        changeButton.addActionListener(e -> changePassword());

        backButton.addActionListener(e -> {
            new Dashboard().setVisible(true);
            dispose();
        });

        mainPanel.add(heading);
        mainPanel.add(currentLabel);
        mainPanel.add(currentPasswordField);
        mainPanel.add(newLabel);
        mainPanel.add(newPasswordField);
        mainPanel.add(confirmLabel);
        mainPanel.add(confirmPasswordField);
        mainPanel.add(changeButton);
        mainPanel.add(backButton);

        add(mainPanel);
    }

    private void changePassword() {

        String currentPassword =
                new String(currentPasswordField.getPassword());

        String newPassword =
                new String(newPasswordField.getPassword());

        String confirmPassword =
                new String(confirmPasswordField.getPassword());

        if (currentPassword.isEmpty()
                || newPassword.isEmpty()
                || confirmPassword.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill in all password fields.");
            return;
        }

        if (newPassword.length() < 8) {

            JOptionPane.showMessageDialog(this,
                    "Your new password must contain at least 8 characters.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {

            JOptionPane.showMessageDialog(this,
                    "The new passwords do not match.");
            return;
        }

        if (currentPassword.equals(newPassword)) {

            JOptionPane.showMessageDialog(this,
                    "Your new password must be different from your current password.");
            return;
        }

        boolean success = authService.changePassword(
                adminUsername,
                currentPassword,
                newPassword
        );

        if (success) {

            JOptionPane.showMessageDialog(this,
                    "Password changed successfully!");
new ActivityLogService().logActivity(
        adminUsername,
        "CHANGE PASSWORD",
        "Administrator changed their password"
);
            new Dashboard().setVisible(true);
            dispose();

        } else {

            JOptionPane.showMessageDialog(this,
                    "Password change failed. Check your current password and try again.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}