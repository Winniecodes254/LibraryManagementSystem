package com.winnie.librarymanagementsystem.service;

import com.winnie.librarymanagementsystem.config.DatabaseConnection;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class ActivityLogService {

    public void logActivity(String adminUsername,
                            String action,
                            String details) {

        String sql = "INSERT INTO activity_logs "
                + "(admin_username, action, details) "
                + "VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, adminUsername);
            ps.setString(2, action);
            ps.setString(3, details);

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public DefaultTableModel getAllLogs() {

        DefaultTableModel model = new DefaultTableModel(
                new String[]{
                    "Log ID",
                    "Admin Username",
                    "Action",
                    "Details",
                    "Activity Date"
                }, 0
        );

        String sql = "SELECT * FROM activity_logs "
                + "ORDER BY activity_date DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("log_id"),
                    rs.getString("admin_username"),
                    rs.getString("action"),
                    rs.getString("details"),
                    rs.getTimestamp("activity_date")
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return model;
    }
        public DefaultTableModel getRecentActivities() {

        DefaultTableModel model = new DefaultTableModel(
                new String[]{
                    "Admin",
                    "Action",
                    "Details",
                    "Date"
                }, 0
        );

        String sql = "SELECT admin_username, action, details, activity_date "
                + "FROM activity_logs "
                + "ORDER BY activity_date DESC "
                + "LIMIT 5";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getString("admin_username"),
                    rs.getString("action"),
                    rs.getString("details"),
                    rs.getTimestamp("activity_date")
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return model;
    }
}