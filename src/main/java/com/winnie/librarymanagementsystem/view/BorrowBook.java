package com.winnie.librarymanagementsystem.view;

import com.winnie.librarymanagementsystem.config.DatabaseConnection;
import com.winnie.librarymanagementsystem.service.BorrowService;
import com.winnie.librarymanagementsystem.service.ActivityLogService;
import com.winnie.librarymanagementsystem.view.Dashboard;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class BorrowBook extends JFrame {

    private final Color NAVY = new Color(19, 25, 45);
    private final Color PURPLE = new Color(124, 92, 255);
    private final Color BACKGROUND = new Color(246, 247, 252);

    private JComboBox<BookItem> bookCombo;
    private JComboBox<MemberItem> memberCombo;
    private JTable borrowTable;

    private BorrowService borrowService;

    public BorrowBook() {

        borrowService = new BorrowService();

        setTitle("Library Management System - Borrow Books");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Heading
      JPanel header = new JPanel(new BorderLayout());
header.setOpaque(false);

JLabel heading = new JLabel("Borrow Books");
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
        // Borrowing form
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        bookCombo = new JComboBox<>();
        memberCombo = new JComboBox<>();

        bookCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        memberCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        formPanel.add(createFieldPanel("Select Available Book", bookCombo));
        formPanel.add(createFieldPanel("Select Member", memberCombo));

        JButton borrowButton = createButton("Borrow Book", PURPLE);
        JButton refreshButton = createButton("Refresh", NAVY);

        formPanel.add(borrowButton);
        formPanel.add(refreshButton);

        // Borrowing records table
        borrowTable = new JTable();
        borrowTable.setRowHeight(40);
        borrowTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        borrowTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13));
        borrowTable.getTableHeader().setBackground(NAVY);
        borrowTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(borrowTable);

        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBackground(BACKGROUND);

        content.add(formPanel, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(content, BorderLayout.CENTER);

        add(mainPanel);

        // Button actions
        borrowButton.addActionListener(e -> borrowBook());
        refreshButton.addActionListener(e -> refreshData());

        refreshData();
    }

    private JPanel createFieldPanel(String label, JComboBox<?> combo) {

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel(label);
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));

        panel.add(title, BorderLayout.NORTH);
        panel.add(combo, BorderLayout.CENTER);

        return panel;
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

    // Load available books
    private void loadBooks() {

        bookCombo.removeAllItems();

        String sql = "SELECT book_id, title FROM books WHERE available > 0";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                bookCombo.addItem(new BookItem(
                        rs.getInt("book_id"),
                        rs.getString("title")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not load books.");
        }
    }

    // Load registered members
    private void loadMembers() {

        memberCombo.removeAllItems();

        String sql = "SELECT member_id, full_name FROM members ORDER BY full_name";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                memberCombo.addItem(new MemberItem(
                        rs.getInt("member_id"),
                        rs.getString("full_name")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not load members.");
        }
    }

    // Borrow selected book
    private void borrowBook() {

        BookItem book = (BookItem) bookCombo.getSelectedItem();
        MemberItem member = (MemberItem) memberCombo.getSelectedItem();

        if (book == null) {
            JOptionPane.showMessageDialog(this, "No available books to borrow.");
            return;
        }

        if (member == null) {
            JOptionPane.showMessageDialog(this, "Register a member first.");
            return;
        }

        boolean success = borrowService.borrowBook(
                book.id,
                member.id
        );

        if (success) {
            JOptionPane.showMessageDialog(
                    this,
                    "Book borrowed successfully!\nDue date: 14 days from today."
            );
            new ActivityLogService().logActivity(
        Dashboard.getCurrentAdminUsername(),
        "BORROW BOOK",
        "Book: " + book.title + " borrowed by member: " + member.name
);
            

            refreshData();

        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Borrowing failed. Check book availability."
            );
        }
    }

    // Load borrowing records
    private void loadBorrowRecords() {

        DefaultTableModel model = new DefaultTableModel(
                new String[]{
                    "Borrow ID", "Book", "Member",
                    "Borrow Date", "Due Date", "Status"
                }, 0
        );

        String sql = """
                SELECT br.borrow_id, b.title, m.full_name,
                       br.borrow_date, br.due_date, br.status
                FROM borrow_records br
                JOIN books b ON br.book_id = b.book_id
                JOIN members m ON br.member_id = m.member_id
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
        }

        borrowTable.setModel(model);
    }

    private void refreshData() {
        loadBooks();
        loadMembers();
        loadBorrowRecords();
    }

    // Book selection item
    private static class BookItem {

        int id;
        String title;

        BookItem(int id, String title) {
            this.id = id;
            this.title = title;
        }

        @Override
        public String toString() {
            return title;
        }
    }

    // Member selection item
    private static class MemberItem {

        int id;
        String name;

        MemberItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}