package com.winnie.librarymanagementsystem.service;

import com.winnie.librarymanagementsystem.config.DatabaseConnection;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class MemberService {

    // Register a new member
    public boolean addMember(String fullName, String email, String phone) {

        String sql = "INSERT INTO members "
                + "(full_name, email, phone, registration_date) "
                + "VALUES (?, ?, ?, CURDATE())";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setString(3, phone);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Retrieve all members
    public DefaultTableModel getAllMembers() {

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Full Name", "Email", "Phone", "Registration Date"}, 0
        );

        String sql = "SELECT * FROM members ORDER BY member_id DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("member_id"),
                    rs.getString("full_name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getDate("registration_date")
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return model;
    }

    // Delete a member
    public boolean deleteMember(int memberId) {

        String sql = "DELETE FROM members WHERE member_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, memberId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update member details
    public boolean updateMember(int memberId, String fullName,
            String email, String phone) {

        String sql = "UPDATE members SET full_name=?, email=?, phone=? "
                + "WHERE member_id=?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setString(3, phone);
            statement.setInt(4, memberId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}