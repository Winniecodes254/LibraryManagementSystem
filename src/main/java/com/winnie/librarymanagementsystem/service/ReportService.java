package com.winnie.librarymanagementsystem.service;

import com.winnie.librarymanagementsystem.config.DatabaseConnection;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.table.DefaultTableModel;

public class ReportService {

    public Map<String, Integer> getLibraryStatistics() {

        Map<String, Integer> statistics = new HashMap<>();

        String[] keys = {
            "Total Books",
            "Registered Members",
            "Borrowed Books",
            "Returned Books",
            "Overdue Books"
        };

        for (String key : keys) {
            statistics.put(key, 0);
        }

        String booksSql =
                "SELECT COALESCE(SUM(quantity), 0) FROM books";

        String membersSql =
                "SELECT COUNT(*) FROM members";

        String borrowedSql =
                "SELECT COUNT(*) FROM borrow_records WHERE status = 'Borrowed'";

        String returnedSql =
                "SELECT COUNT(*) FROM borrow_records WHERE status = 'Returned'";

        String overdueSql =
                "SELECT COUNT(*) FROM borrow_records "
                + "WHERE status = 'Borrowed' AND due_date < CURDATE()";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return statistics;
            }

            statistics.put("Total Books",
                    getCount(con, booksSql));

            statistics.put("Registered Members",
                    getCount(con, membersSql));

            statistics.put("Borrowed Books",
                    getCount(con, borrowedSql));

            statistics.put("Returned Books",
                    getCount(con, returnedSql));

            statistics.put("Overdue Books",
                    getCount(con, overdueSql));

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return statistics;
    }

    private int getCount(Connection con, String sql)
            throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    public DefaultTableModel getMostBorrowedBooks() {

        DefaultTableModel model = new DefaultTableModel(
                new String[]{
                    "Book ID",
                    "Book Title",
                    "Author",
                    "Times Borrowed"
                }, 0
        );

        String sql =
                "SELECT b.book_id, b.title, b.author, "
                + "COUNT(br.borrow_id) AS times_borrowed "
                + "FROM books b "
                + "INNER JOIN borrow_records br "
                + "ON b.book_id = br.book_id "
                + "GROUP BY b.book_id, b.title, b.author "
                + "ORDER BY times_borrowed DESC";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return model;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    model.addRow(new Object[]{
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("times_borrowed")
                    });
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return model;
    }
}