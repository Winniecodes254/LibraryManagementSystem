package com.winnie.librarymanagementsystem.view;

import com.winnie.librarymanagementsystem.service.BookService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import com.winnie.librarymanagementsystem.service.ActivityLogService;
import java.awt.*;

public class BookManagement extends JFrame {

    private JTextField titleField;
    private JTextField authorField;
    private JTextField categoryField;
    private JTextField isbnField;
    private JTextField quantityField;
    private JTextField searchField;

    private JTable bookTable;
    private DefaultTableModel tableModel;

    private final BookService bookService = new BookService();

    private final Color NAVY = new Color(19, 25, 45);
    private final Color PURPLE = new Color(124, 92, 255);

    public BookManagement() {

        setTitle("Library Management - Book Management");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel heading = new JLabel("Book Management");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 26));
        heading.setForeground(Color.WHITE);

        header.add(heading, BorderLayout.WEST);
        JButton backButton = createButton("← Back to Dashboard", PURPLE);

backButton.addActionListener(e -> {
    dispose();
    new Dashboard().setVisible(true);
});

header.add(backButton, BorderLayout.EAST);
        
        

        add(header, BorderLayout.NORTH);

        // MAIN PANEL
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(new Color(246, 247, 252));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // FORM
        JPanel formPanel = new JPanel(new GridLayout(2, 5, 12, 12));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        titleField = new JTextField();
        authorField = new JTextField();
        categoryField = new JTextField();
        isbnField = new JTextField();
        quantityField = new JTextField();

        formPanel.add(createField("Book Title", titleField));
        formPanel.add(createField("Author", authorField));
        formPanel.add(createField("Category", categoryField));
        formPanel.add(createField("ISBN", isbnField));
        formPanel.add(createField("Quantity", quantityField));

        JButton addButton = createButton("Add Book", PURPLE);
        JButton editButton = createButton("Update Book", new Color(40, 140, 110));
        JButton deleteButton = createButton("Delete Book", new Color(210, 65, 65));
        JButton clearButton = createButton("Clear Fields", NAVY);

        formPanel.add(addButton);
        formPanel.add(editButton);
        formPanel.add(deleteButton);
        formPanel.add(clearButton);

        // TABLE
        tableModel = bookService.getAllBooks();

        bookTable = new JTable(tableModel);
        bookTable.setRowHeight(38);
        bookTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        bookTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        JScrollPane scrollPane = new JScrollPane(bookTable);

        // SEARCH
        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.setOpaque(false);

        searchField = new JTextField();

        JButton searchButton = createButton("Search", PURPLE);
        JButton refreshButton = createButton("Refresh", NAVY);

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);
        searchPanel.add(refreshButton, BorderLayout.WEST);

        JPanel content = new JPanel(new BorderLayout(15, 15));
content.setOpaque(false);

JPanel topSection = new JPanel(new BorderLayout(10, 10));
topSection.setOpaque(false);

topSection.add(formPanel, BorderLayout.NORTH);
topSection.add(searchPanel, BorderLayout.SOUTH);

content.add(topSection, BorderLayout.NORTH);
content.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(content, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // BUTTON ACTIONS

        addButton.addActionListener(e -> addBook());

        editButton.addActionListener(e -> updateBook());

        deleteButton.addActionListener(e -> deleteBook());

        clearButton.addActionListener(e -> clearFields());

        refreshButton.addActionListener(e -> loadBooks());

        searchButton.addActionListener(e -> searchBooks());

        bookTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                fillFields();
            }

        });

        setVisible(true);
    }

    private JPanel createField(String label, JTextField field) {

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel(label);
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));

        panel.add(title, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);

        return button;
    }

    private void addBook() {

        try {

            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            String category = categoryField.getText().trim();
            String isbn = isbnField.getText().trim();
            int quantity = Integer.parseInt(quantityField.getText());

          if (title.trim().isEmpty()
        || author.trim().isEmpty()
        || category.trim().isEmpty()
        || isbn.trim().isEmpty()
        || quantity <= 0
        || quantity > 10000) {

    JOptionPane.showMessageDialog(this,
            "Please enter valid details. Quantity must be between 1 and 10,000.");

    return;
}
                
            boolean success = bookService.addBook(
                    title, author, category, isbn, quantity
            );

            if (success) {

                JOptionPane.showMessageDialog(this, "Book added successfully!");
                new ActivityLogService().logActivity(
        Dashboard.getCurrentAdminUsername(),
        "ADD BOOK",
        "Added book: " + title
);

                loadBooks();
                clearFields();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Could not add book. Check whether the ISBN already exists.");

            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this,
                    "Quantity must be a valid number.");

        }
    }
private void updateBook() {

    int row = bookTable.getSelectedRow();

    if (row == -1) {
        JOptionPane.showMessageDialog(this,
                "Please select a book to update.");
        return;
    }

    try {

        int id = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String category = categoryField.getText().trim();
        String isbn = isbnField.getText().trim();

        int quantity = Integer.parseInt(
                quantityField.getText().trim()
        );

        if (title.isEmpty() || author.isEmpty()
                || category.isEmpty() || isbn.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "All book fields are required.");
            return;
        }

        if (quantity <= 0 || quantity > 10000) {
            JOptionPane.showMessageDialog(this,
                    "Quantity must be between 1 and 10,000.");
            return;
        }

        boolean success = bookService.updateBook(
                id, title, author, category, isbn, quantity
        );

        if (success) {

            JOptionPane.showMessageDialog(this,
                    "Book updated successfully!");
new ActivityLogService().logActivity(
        Dashboard.getCurrentAdminUsername(),
        "UPDATE BOOK",
        "Updated book: " + title
);
            loadBooks();
            clearFields();

        } else {

            JOptionPane.showMessageDialog(this,
                    "Update failed. Possible reasons:\n"
                    + "1. Quantity is lower than the number of borrowed copies.\n"
                    + "2. ISBN already belongs to another book.\n"
                    + "3. The selected book no longer exists.");

        }

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(this,
                "Quantity must be a valid whole number.");

    }
}

    private void deleteBook() {

        int row = bookTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(this,
                    "Select a book to delete.");

            return;
        }

        int id = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );
        String title = tableModel.getValueAt(row, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this book?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            boolean success = bookService.deleteBook(id);

            if (success) {

                JOptionPane.showMessageDialog(this,
                        "Book deleted successfully!");
new ActivityLogService().logActivity(
        Dashboard.getCurrentAdminUsername(),
        "DELETE BOOK",
        "Deleted book: " + title
);
                loadBooks();
                clearFields();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Could not delete book. It may have borrowing records.");

            }
        }
    }

    private void fillFields() {

        int row = bookTable.getSelectedRow();

        if (row != -1) {

            titleField.setText(tableModel.getValueAt(row, 1).toString());
            authorField.setText(tableModel.getValueAt(row, 2).toString());
            categoryField.setText(tableModel.getValueAt(row, 3).toString());
            isbnField.setText(tableModel.getValueAt(row, 4).toString());
            quantityField.setText(tableModel.getValueAt(row, 5).toString());

        }
    }

    private void loadBooks() {

        tableModel = bookService.getAllBooks();
        bookTable.setModel(tableModel);

    }

    private void searchBooks() {

        String keyword = searchField.getText().trim();

        DefaultTableModel allBooks = bookService.getAllBooks();

        DefaultTableModel filtered = new DefaultTableModel(
                new String[]{"ID", "Title", "Author",
                    "Category", "ISBN", "Quantity", "Available"}, 0
        );

        for (int i = 0; i < allBooks.getRowCount(); i++) {

            String title = allBooks.getValueAt(i, 1).toString();
            String author = allBooks.getValueAt(i, 2).toString();

            if (title.toLowerCase().contains(keyword.toLowerCase())
                    || author.toLowerCase().contains(keyword.toLowerCase())) {

                filtered.addRow(new Object[]{
                    allBooks.getValueAt(i, 0),
                    allBooks.getValueAt(i, 1),
                    allBooks.getValueAt(i, 2),
                    allBooks.getValueAt(i, 3),
                    allBooks.getValueAt(i, 4),
                    allBooks.getValueAt(i, 5),
                    allBooks.getValueAt(i, 6)
                });
            }
        }

        bookTable.setModel(filtered);
        tableModel = filtered;

    }

    private void clearFields() {

        titleField.setText("");
        authorField.setText("");
        categoryField.setText("");
        isbnField.setText("");
        quantityField.setText("");

        bookTable.clearSelection();

    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new BookManagement());

    }
}