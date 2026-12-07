package com.winnie.librarymanagementsystem.view;

import javax.swing.*;
import java.awt.*;
import com.winnie.librarymanagementsystem.service.AuthService;
import com.winnie.librarymanagementsystem.service.ActivityLogService;
public class LoginForm extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginForm() {

        setTitle("Library Management System - Login");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        // Left panel
        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(new Color(19, 25, 45));
        leftPanel.setLayout(new GridBagLayout());

        JLabel welcomeLabel = new JLabel("WELCOME BACK");
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));

        JLabel subtitle = new JLabel("Library Management System");
        subtitle.setForeground(new Color(180, 185, 205));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        JPanel branding = new JPanel();
        branding.setOpaque(false);
        branding.setLayout(new BoxLayout(branding, BoxLayout.Y_AXIS));

        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        branding.add(welcomeLabel);
        branding.add(Box.createVerticalStrut(15));
        branding.add(subtitle);

        leftPanel.add(branding);

        // Right panel
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setLayout(null);

        JLabel loginTitle = new JLabel("Admin Login");
        loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        loginTitle.setBounds(70, 65, 250, 40);

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setBounds(70, 140, 250, 25);

        usernameField = new JTextField();
        usernameField.setBounds(70, 170, 300, 40);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setBounds(70, 230, 250, 25);

        passwordField = new JPasswordField();
        passwordField.setBounds(70, 260, 300, 40);

        JButton loginButton = new JButton("LOGIN");
        loginButton.setBounds(70, 340, 300, 45);
        loginButton.setBackground(new Color(124, 92, 255));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginButton.setFocusPainted(false);

        rightPanel.add(loginTitle);
        rightPanel.add(usernameLabel);
        rightPanel.add(usernameField);
        rightPanel.add(passwordLabel);
        rightPanel.add(passwordField);
        loginButton.addActionListener(e -> {

    String username = usernameField.getText();

    String password = new String(passwordField.getPassword());

    AuthService authService = new AuthService();
if (authService.authenticate(username, password)) {
ActivityLogService logService = new ActivityLogService();

logService.logActivity(
        username,
        "LOGIN",
        "Administrator logged into the system"
);
    JOptionPane.showMessageDialog(
            this,
            "Login successful! Welcome."
    );

   new Dashboard(username).setVisible(true);
dispose();


    } else {

        JOptionPane.showMessageDialog(
                this,
                "Invalid username or password.",
                "Login Failed",
                JOptionPane.ERROR_MESSAGE
        );
    }
});
        rightPanel.add(loginButton);

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);

        add(mainPanel);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}