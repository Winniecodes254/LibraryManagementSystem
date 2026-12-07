package com.winnie.librarymanagementsystem.view;

import com.winnie.librarymanagementsystem.config.DatabaseConnection;
import com.winnie.librarymanagementsystem.service.ReturnService;
import com.winnie.librarymanagementsystem.service.ActivityLogService;
import com.winnie.librarymanagementsystem.view.Dashboard;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReturnBook extends JFrame {

    private final Color NAVY = new Color(19, 25, 45);
    private final Color PURPLE = new Color(124, 92, 255);
    private final Color BACKGROUND = new Color(246, 247, 252);

    private JTable borrowTable;
    private ReturnService returnService;

    public ReturnBook() {

        returnService = new ReturnService();

        setTitle("Library Management System - Return Books");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

       JPanel header = new JPanel(new BorderLayout());
header.setOpaque(false);

JLabel heading = new JLabel("Return Books");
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
        // Borrowing records table
        borrowTable = new JTable();
        borrowTable.setRowHeight(40);
        borrowTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        borrowTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13));
        borrowTable.getTableHeader().setBackground(NAVY);
        borrowTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(borrowTable);

        // Buttons
        JButton returnButton = createButton("Return Selected Book", PURPLE);
        JButton refreshButton = createButton("Refresh", NAVY);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        buttonPanel.setBackground(BACKGROUND);

        buttonPanel.add(returnButton);
        buttonPanel.add(refreshButton);

        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBackground(BACKGROUND);

        content.add(buttonPanel, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(content, BorderLayout.CENTER);

        add(mainPanel);

        returnButton.addActionListener(e -> returnSelectedBook());
        refreshButton.addActionListener(e -> loadBorrowedBooks());

        loadBorrowedBooks();
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // Load books that have not yet been returned
    private void loadBorrowedBooks() {

        DefaultTableModel model = new DefaultTableModel(
                new String[]{
                    "Borrow ID",
                    "Book Title",
                    "Member Name",
                    "Borrow Date",
                    "Due Date",
                    "Status"
                }, 0
        );

        String sql = """
                SELECT br.borrow_id, b.title, m.full_name,
                       br.borrow_date, br.due_date, br.status
                FROM borrow_records br
                JOIN books b ON br.book_id = b.book_id
                JOIN members m ON br.member_id = m.member_id
                WHERE br.status = 'Borrowed'
                ORDER BY br.borrow_id DESC
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("borrow_id"),
                    rs.getString("title"),
                    rs.getString("full_name"),
                    rs.getDate("borrow_date"),
                    rs.getDate("due_date"),
                    rs.getString("status")
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not load borrowing records.");
        }

        borrowTable.setModel(model);
    }

    // Return selected book
    private void returnSelectedBook() {

        int row = borrowTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a borrowed book.");
            return;
        }

        int borrowId = (int) borrowTable.getValueAt(row, 0);
String bookTitle = borrowTable.getValueAt(row, 1).toString();

String memberName = borrowTable.getValueAt(row, 2).toString();
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to return this book?",
                "Confirm Return",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            boolean success = returnService.returnBook(borrowId);

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Book returned successfully!"
                );
                new ActivityLogService().logActivity(
        Dashboard.getCurrentAdminUsername(),
        "RETURN BOOK",
        "Book: " + bookTitle + " returned by member: " + memberName
);

                loadBorrowedBooks();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Book return failed. Please try again."
                );
            }
        }
    }
}