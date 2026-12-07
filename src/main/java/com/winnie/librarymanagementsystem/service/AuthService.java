package com.winnie.librarymanagementsystem.service;

import com.winnie.librarymanagementsystem.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AuthService {

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    public boolean authenticate(String username, String password) {

        String sql = "SELECT password FROM admins WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, username);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        String storedPassword =
                                result.getString("password");

                        if (storedPassword.startsWith("PBKDF2$")) {
                            return verifyPassword(password, storedPassword);
                        }

                        // Support existing plain-text passwords.
                        if (storedPassword.equals(password)) {

                            // Upgrade the old password to a secure hash.
                            updateStoredPassword(username, hashPassword(password));

                            return true;
                        }
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean changePassword(String username,
                                  String currentPassword,
                                  String newPassword) {

        if (!authenticate(username, currentPassword)) {
            return false;
        }

        String hashedPassword = hashPassword(newPassword);

        return updateStoredPassword(username, hashedPassword);
    }

    private boolean updateStoredPassword(String username,
                                         String hashedPassword) {

        String sql = "UPDATE admins SET password = ? WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, hashedPassword);
                statement.setString(2, username);

                return statement.executeUpdate() > 0;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private String hashPassword(String password) {

        try {

            byte[] salt = new byte[SALT_LENGTH];
            new SecureRandom().nextBytes(salt);

            KeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    ITERATIONS,
                    KEY_LENGTH
            );

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return "PBKDF2$" + ITERATIONS + "$"
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new RuntimeException("Password hashing failed.", e);
        }
    }

    private boolean verifyPassword(String password, String storedHash) {

        try {

            String[] parts = storedHash.split("\\$");

            if (parts.length != 4) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            if (iterations <= 0 || iterations > 1000000) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

            KeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    iterations,
                    expectedHash.length * 8
            );

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] actualHash = factory.generateSecret(spec).getEncoded();

            return MessageDigest.isEqual(expectedHash, actualHash);

        } catch (Exception e) {
            return false;
        }
    }
    public boolean changeUsername(String currentUsername,
                              String newUsername) {

    String sql = "UPDATE admins SET username = ? WHERE username = ?";

    try (Connection connection = DatabaseConnection.getConnection()) {

        if (connection == null) {
            return false;
        }

        try (PreparedStatement statement =
                connection.prepareStatement(sql)) {

            statement.setString(1, newUsername);
            statement.setString(2, currentUsername);

            return statement.executeUpdate() > 0;
        }

    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}
}