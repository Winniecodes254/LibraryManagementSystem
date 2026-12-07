package com.winnie.librarymanagementsystem.service;

import com.winnie.librarymanagementsystem.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DashboardService {

    public int[] getDashboardStats() {

        int[] stats = new int[4];

        String sql = """
            SELECT
                COALESCE((SELECT SUM(quantity) FROM books), 0) AS total_books,
                COALESCE((SELECT SUM(available) FROM books), 0) AS available_books,
                COALESCE((SELECT SUM(quantity - available) FROM books), 0) AS borrowed_books,
                COALESCE((SELECT COUNT(*) FROM members), 0) AS total_members
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {

                stats[0] = result.getInt("total_books");
                stats[1] = result.getInt("available_books");
                stats[2] = result.getInt("borrowed_books");
                stats[3] = result.getInt("total_members");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return stats;
    }
    public int getLowStockCount() {

    int count = 0;

    String sql = """
        SELECT COUNT(*) AS low_stock
        FROM books
        WHERE available <= 2
        """;

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        if (result.next()) {
            count = result.getInt("low_stock");
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return count;
}
    public String getLowStockBooks() {

    StringBuilder booksList = new StringBuilder();

    String sql = """
        SELECT title, available
        FROM books
        WHERE available <= 2
        ORDER BY available ASC
        """;

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        while (result.next()) {

            booksList.append("• ")
                    .append(result.getString("title"))
                    .append(" — ")
                    .append(result.getInt("available"))
                    .append(" copies remaining\n");
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return booksList.toString();
}
}