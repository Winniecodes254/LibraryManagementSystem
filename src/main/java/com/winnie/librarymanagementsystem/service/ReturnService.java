package com.winnie.librarymanagementsystem.service;

import com.winnie.librarymanagementsystem.config.DatabaseConnection;
import java.sql.*;

public class ReturnService {

    public boolean returnBook(int borrowId) {

        String checkBorrowSql = """
                SELECT book_id
                FROM borrow_records
                WHERE borrow_id = ?
                AND status = 'Borrowed'
                FOR UPDATE
                """;

        String checkBookSql = """
                SELECT quantity, available
                FROM books
                WHERE book_id = ?
                FOR UPDATE
                """;

        String returnSql = """
                UPDATE borrow_records
                SET return_date = CURDATE(),
                    status = 'Returned'
                WHERE borrow_id = ?
                AND status = 'Borrowed'
                """;

        String updateBookSql = """
                UPDATE books
                SET available = available + 1
                WHERE book_id = ?
                AND available < quantity
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            connection.setAutoCommit(false);

            try {

                int bookId;

                // Find active borrowing record
                try (PreparedStatement check =
                        connection.prepareStatement(checkBorrowSql)) {

                    check.setInt(1, borrowId);

                    try (ResultSet rs = check.executeQuery()) {

                        if (!rs.next()) {
                            connection.rollback();
                            return false;
                        }

                        bookId = rs.getInt("book_id");
                    }
                }

                // Lock and validate book inventory
                try (PreparedStatement check =
                        connection.prepareStatement(checkBookSql)) {

                    check.setInt(1, bookId);

                    try (ResultSet rs = check.executeQuery()) {

                        if (!rs.next()) {
                            connection.rollback();
                            return false;
                        }

                        int quantity = rs.getInt("quantity");
                        int available = rs.getInt("available");

                        if (available >= quantity || available < 0) {
                            connection.rollback();
                            return false;
                        }
                    }
                }

                // Mark borrowing record as returned
                try (PreparedStatement update =
                        connection.prepareStatement(returnSql)) {

                    update.setInt(1, borrowId);

                    if (update.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                // Increase available quantity
                try (PreparedStatement update =
                        connection.prepareStatement(updateBookSql)) {

                    update.setInt(1, bookId);

                    if (update.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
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