package com.winnie.librarymanagementsystem.service;

import com.winnie.librarymanagementsystem.config.DatabaseConnection;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class BookService {

    public boolean addBook(String title, String author,
                           String category, String isbn, int quantity) {

        String sql = "INSERT INTO books "
                + "(title, author, category, isbn, quantity, available) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) {
                return false;
            }

            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, category);
            ps.setString(4, isbn);
            ps.setInt(5, quantity);
            ps.setInt(6, quantity);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public DefaultTableModel getAllBooks() {

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Title", "Author",
                    "Category", "ISBN", "Quantity", "Available"}, 0
        );

        String sql = "SELECT * FROM books";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("book_id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("category"),
                    rs.getString("isbn"),
                    rs.getInt("quantity"),
                    rs.getInt("available")
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return model;
    }

    public boolean deleteBook(int bookId) {

    String checkSql = "SELECT COUNT(*) FROM borrow_records WHERE book_id = ?";
    String deleteSql = "DELETE FROM books WHERE book_id = ?";

    try (Connection con = DatabaseConnection.getConnection()) {

        if (con == null) {
            return false;
        }

        // Check whether the book has borrowing history
        try (PreparedStatement check = con.prepareStatement(checkSql)) {

            check.setInt(1, bookId);

            try (ResultSet rs = check.executeQuery()) {

                if (rs.next() && rs.getInt(1) > 0) {
                    return false;
                }
            }
        }

        // Delete only if no borrowing history exists
        try (PreparedStatement delete = con.prepareStatement(deleteSql)) {

            delete.setInt(1, bookId);

            return delete.executeUpdate() > 0;
        }

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
    }
   public boolean updateBook(int bookId, String title,
                          String author, String category,
                          String isbn, int quantity) {

    String checkSql = "SELECT quantity, available FROM books WHERE book_id = ?";
    String updateSql = "UPDATE books SET title=?, author=?, "
            + "category=?, isbn=?, quantity=?, "
            + "available = available + (? - quantity) "
            + "WHERE book_id=?";

    try (Connection con = DatabaseConnection.getConnection()) {

        if (con == null) {
            return false;
        }

        try (PreparedStatement check = con.prepareStatement(checkSql)) {

            check.setInt(1, bookId);

            try (ResultSet rs = check.executeQuery()) {

                if (!rs.next()) {
                    return false;
                }

                int currentQuantity = rs.getInt("quantity");
                int available = rs.getInt("available");
                int borrowed = currentQuantity - available;

                if (quantity < borrowed || quantity <= 0) {
                    return false;
                }
            }
        }

        try (PreparedStatement ps = con.prepareStatement(updateSql)) {

            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, category);
            ps.setString(4, isbn);
            ps.setInt(5, quantity);
            ps.setInt(6, quantity);
            ps.setInt(7, bookId);

            return ps.executeUpdate() > 0;
        }

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
}
