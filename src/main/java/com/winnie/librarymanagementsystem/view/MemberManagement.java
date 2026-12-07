package com.winnie.librarymanagementsystem.view;

import com.winnie.librarymanagementsystem.service.MemberService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import com.winnie.librarymanagementsystem.service.ActivityLogService;
import com.winnie.librarymanagementsystem.view.Dashboard;

public class MemberManagement extends JFrame {

    private final Color NAVY = new Color(19, 25, 45);
    private final Color PURPLE = new Color(124, 92, 255);
    private final Color BACKGROUND = new Color(246, 247, 252);

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField searchField;

    private JTable memberTable;
    private MemberService memberService;

    public MemberManagement() {

        memberService = new MemberService();

        setTitle("Library Management System - Members");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Header
       // Header
JPanel header = new JPanel(new BorderLayout());
header.setOpaque(false);

JLabel heading = new JLabel("Member Management");
heading.setFont(new Font("Segoe UI", Font.BOLD, 28));
heading.setForeground(NAVY);

JButton backButton = new JButton("← Back to Dashboard");
backButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
backButton.setForeground(Color.WHITE);
backButton.setBackground(PURPLE);
backButton.setFocusPainted(false);
backButton.setBorderPainted(false);

backButton.addActionListener(e -> {
    new Dashboard().setVisible(true);
    dispose();
});

header.add(heading, BorderLayout.WEST);
header.add(backButton, BorderLayout.EAST);

mainPanel.add(header, BorderLayout.NORTH);
        // Form
        JPanel formPanel = new JPanel(new GridLayout(2, 3, 15, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();

        formPanel.add(createFieldPanel("Full Name", nameField));
        formPanel.add(createFieldPanel("Email Address", emailField));
        formPanel.add(createFieldPanel("Phone Number", phoneField));

        JButton addButton = createButton("Add Member", PURPLE);
        JButton updateButton = createButton("Update Member", NAVY);
        JButton deleteButton = createButton("Delete Member", new Color(200, 60, 60));
        JButton clearButton = createButton("Clear Fields", new Color(100, 110, 125));

        formPanel.add(addButton);
        formPanel.add(updateButton);
        formPanel.add(deleteButton);
        formPanel.add(clearButton);

        // Search
        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.setBackground(BACKGROUND);

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JButton searchButton = createButton("Search", PURPLE);
        JButton refreshButton = createButton("Refresh", NAVY);

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);
        searchPanel.add(refreshButton, BorderLayout.WEST);

        // Table
        memberTable = new JTable();
        memberTable.setRowHeight(40);
        memberTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        memberTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13));
        memberTable.getTableHeader().setBackground(NAVY);
        memberTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(memberTable);

        JPanel topSection = new JPanel(new BorderLayout(15, 15));
        topSection.setBackground(BACKGROUND);
        topSection.add(formPanel, BorderLayout.NORTH);
        topSection.add(searchPanel, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBackground(BACKGROUND);
        content.add(topSection, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(content, BorderLayout.CENTER);

        add(mainPanel);

        // Button actions
        addButton.addActionListener(e -> addMember());
        updateButton.addActionListener(e -> updateMember());
        deleteButton.addActionListener(e -> deleteMember());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> loadMembers());
        searchButton.addActionListener(e -> searchMembers());

        memberTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFields();
            }
        });

        loadMembers();
    }

    private JPanel createFieldPanel(String label, JTextField field) {

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel(label);
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));

        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        panel.add(title, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void addMember() {

    String name = nameField.getText().trim();
    String email = emailField.getText().trim();
    String phone = phoneField.getText().trim();

    // Validate name
    if (name.isEmpty() || name.length() < 2) {
        JOptionPane.showMessageDialog(this,
                "Enter a valid full name (at least 2 characters).");
        return;
    }

    // Validate email if provided
    if (!email.isEmpty()
            && !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

        JOptionPane.showMessageDialog(this,
                "Enter a valid email address.");
        return;
    }

    // Validate phone if provided
    if (!phone.isEmpty()) {

        String cleanPhone = phone.replaceAll("[\\s()-]", "");

        if (!cleanPhone.matches("\\+?[0-9]{7,15}")) {

            JOptionPane.showMessageDialog(this,
                    "Enter a valid phone number (7–15 digits).");
            return;
        }
    }

    // Register member
    if (memberService.addMember(name, email, phone)) {

        JOptionPane.showMessageDialog(this,
                "Member registered successfully!");
new ActivityLogService().logActivity(
        Dashboard.getCurrentAdminUsername(),
        "REGISTER MEMBER",
        "Registered member: " + name
);
        clearFields();
        loadMembers();

    } else {

        JOptionPane.showMessageDialog(this,
                "Failed to register member.");
    }
}

    private void updateMember() {

        int row = memberTable.getSelectedRow() ;

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a member to update.");
            return;
        }

        int memberId = (int) memberTable.getValueAt(row, 0);

        boolean success = memberService.updateMember(
                memberId,
                nameField.getText().trim(),
                emailField.getText().trim(),
                phoneField.getText().trim()
        );

        if (success) {
            JOptionPane.showMessageDialog(this, "Member updated successfully!");
            clearFields();
            loadMembers();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update member.");
        }
    }

    private void deleteMember() {

        int row = memberTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a member to delete.");
            return;
        }

        int memberId = (int) memberTable.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this member?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            if (memberService.deleteMember(memberId)) {
                JOptionPane.showMessageDialog(this, "Member deleted successfully!");
                clearFields();
                loadMembers();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Could not delete member. They may have existing borrowing records."
                );
            }
        }
    }

    private void fillFields() {

        int row = memberTable.getSelectedRow();

        if (row != -1) {
            nameField.setText(memberTable.getValueAt(row, 1).toString());

            Object email = memberTable.getValueAt(row, 2);
            Object phone = memberTable.getValueAt(row, 3);

            emailField.setText(email == null ? "" : email.toString());
            phoneField.setText(phone == null ? "" : phone.toString());
        }
    }

    private void loadMembers() {
        memberTable.setModel(memberService.getAllMembers());
    }

    private void searchMembers() {

        String search = searchField.getText().trim().toLowerCase();

        DefaultTableModel model = memberService.getAllMembers();
        DefaultTableModel filteredModel = new DefaultTableModel(
                new String[]{"ID", "Full Name", "Email", "Phone", "Registration Date"}, 0
        );

        for (int i = 0; i < model.getRowCount(); i++) {

            String name = String.valueOf(model.getValueAt(i, 1)).toLowerCase();
            String email = String.valueOf(model.getValueAt(i, 2)).toLowerCase();
            String phone = String.valueOf(model.getValueAt(i, 3)).toLowerCase();

            if (name.contains(search) || email.contains(search) || phone.contains(search)) {
                filteredModel.addRow(new Object[]{
                    model.getValueAt(i, 0),
                    model.getValueAt(i, 1),
                    model.getValueAt(i, 2),
                    model.getValueAt(i, 3),
                    model.getValueAt(i, 4)
                });
            }
        }

        memberTable.setModel(filteredModel);
    }

    private void clearFields() {
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        memberTable.clearSelection();
    }
}