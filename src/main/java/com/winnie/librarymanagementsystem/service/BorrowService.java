package com.winnie.librarymanagementsystem.service;

import com.winnie.librarymanagementsystem.config.DatabaseConnection;
import java.sql.*;

public class BorrowService {

    public boolean borrowBook(int bookId, int memberId) {

        String checkSql = """
                SELECT quantity, available
                FROM books
                WHERE book_id = ?
                FOR UPDATE
                """;

        String updateSql = """
                UPDATE books
                SET available = available - 1
                WHERE book_id = ?
                AND available > 0
                AND available <= quantity
                """;

        String borrowSql = """
                INSERT INTO borrow_records
                (book_id, member_id, borrow_date, due_date, status)
                VALUES (?, ?, CURDATE(),
                DATE_ADD(CURDATE(), INTERVAL 14 DAY), 'Borrowed')
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            connection.setAutoCommit(false);

            try {

                // Lock and check the book
                try (PreparedStatement check =
                        connection.prepareStatement(checkSql)) {

                    check.setInt(1, bookId);

                    try (ResultSet rs = check.executeQuery()) {

                        if (!rs.next()) {
                            connection.rollback();
                            return false;
                        }

                        int quantity = rs.getInt("quantity");
                        int available = rs.getInt("available");

                        if (available <= 0 || available > quantity) {
                            connection.rollback();
                            return false;
                        }
                    }
                }

                // Reduce available quantity
                try (PreparedStatement update =
                        connection.prepareStatement(updateSql)) {

                    update.setInt(1, bookId);

                    if (update.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                // Create borrowing record
                try (PreparedStatement borrow =
                        connection.prepareStatement(borrowSql)) {

                    borrow.setInt(1, bookId);
                    borrow.setInt(2, memberId);

                    borrow.executeUpdate();
                }

                connection.commit();
                return true;

            } catch (SQLException e) {

                connection.rollback();
                throw e;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }
}