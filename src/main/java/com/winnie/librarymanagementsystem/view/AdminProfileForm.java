 package com.winnie.librarymanagementsystem.view;
import com.winnie.librarymanagementsystem.service.ActivityLogService;
import com.winnie.librarymanagementsystem.service.AuthService;

import javax.swing.*;
import java.awt.*;

public class AdminProfileForm extends JFrame {

    private final String adminUsername;
    private final AuthService authService = new AuthService();

    private final Color NAVY = new Color(19, 25, 45);
    private final Color PURPLE = new Color(124, 92, 255);

    private JLabel usernameLabel;
    private JTextField newUsernameField;

    public AdminProfileForm(String adminUsername) {

        this.adminUsername = adminUsername;

        setTitle("Administrator Profile");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(null);
        mainPanel.setBackground(Color.WHITE);

        JLabel heading = new JLabel("My Administrator Profile");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 26));
        heading.setForeground(NAVY);
        heading.setBounds(90, 35, 420, 40);

        JLabel currentLabel = new JLabel("Current Username");
        currentLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        currentLabel.setBounds(80, 115, 400, 25);

        usernameLabel = new JLabel(adminUsername);
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        usernameLabel.setForeground(PURPLE);
        usernameLabel.setBounds(80, 145, 400, 30);

        JLabel newLabel = new JLabel("New Username");
        newLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        newLabel.setBounds(80, 205, 400, 25);

        newUsernameField = new JTextField();
        newUsernameField.setBounds(80, 235, 420, 40);
        newUsernameField.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        JButton updateButton = new JButton("UPDATE USERNAME");
        updateButton.setBounds(80, 300, 420, 42);
        updateButton.setBackground(PURPLE);
        updateButton.setForeground(Color.WHITE);
        updateButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        updateButton.setFocusPainted(false);

        JButton backButton = new JButton("Back to Dashboard");
        backButton.setBounds(80, 355, 420, 30);
        backButton.setBackground(Color.WHITE);
        backButton.setForeground(NAVY);
        backButton.setBorderPainted(false);

        updateButton.addActionListener(e -> updateUsername());

        backButton.addActionListener(e -> {
            new Dashboard().setVisible(true);
            dispose();
        });

        mainPanel.add(heading);
        mainPanel.add(currentLabel);
        mainPanel.add(usernameLabel);
        mainPanel.add(newLabel);
        mainPanel.add(newUsernameField);
        mainPanel.add(updateButton);
        mainPanel.add(backButton);

        add(mainPanel);
    }

    private void updateUsername() {

        String newUsername = newUsernameField.getText().trim();

        if (newUsername.isEmpty() || newUsername.length() < 3) {
            JOptionPane.showMessageDialog(this,
                    "Username must contain at least 3 characters.");
            return;
        }

        if (newUsername.length() > 50) {
            JOptionPane.showMessageDialog(this,
                    "Username cannot exceed 50 characters.");
            return;
        }

        if (newUsername.equals(adminUsername)) {
            JOptionPane.showMessageDialog(this,
                    "This is already your current username.");
            return;
        }

        boolean success = authService.changeUsername(
                adminUsername, newUsername
        );

       if (success) {

    new ActivityLogService().logActivity(
            adminUsername,
            "CHANGE USERNAME",
            "Administrator changed username to: " + newUsername
    );

    Dashboard.setCurrentAdminUsername(newUsername);

    JOptionPane.showMessageDialog(this,
            "Username updated successfully!");

    usernameLabel.setText(newUsername);
    newUsernameField.setText("");

    dispose();
    new AdminProfileForm(newUsername).setVisible(true);

} else {

    JOptionPane.showMessageDialog(this,
            "Username update failed. It may already be in use.");
}
    }
}