package com.supermarket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * Handles user authentication via JDBC and role-based redirection.
 */
public final class Login {
    private Login() {
    }

    /**
     * Prompts for username and password, authenticates against MySQL, and returns the User if valid.
     * Returns null if authentication fails or a database error occurs.
     */
    public static User authenticate(Scanner scanner) {
        System.out.println();
        System.out.println("====================================");
        System.out.println("             USER LOGIN");
        System.out.println("====================================");

        String username = InputUtil.readNonEmptyString(scanner, "Enter username: ").toLowerCase();
        String password = InputUtil.readNonEmptyString(scanner, "Enter password: ");

        String sql = "SELECT user_id, name, username, password_hash, role, created_at FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Invalid username or password.");
                    return null;
                }

                String storedHash = rs.getString("password_hash");
                if (!PasswordUtil.verifyPassword(password, storedHash)) {
                    System.out.println("Invalid username or password.");
                    return null;
                }

                User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getTimestamp("created_at")
                );

                System.out.println("Login successful! Welcome, " + user.getName() + " (" + user.getRole() + ").");
                return user;
            }
        } catch (SQLException e) {
            System.out.println("Database error during login: " + e.getMessage());
            return null;
        }
    }

    /**
     * Authenticates the user and routes them to Admin Dashboard or Staff Home Menu based on role.
     *
     * @return true if the application should keep running (user logged out or login failed),
     *         false if the user chose Exit inside their dashboard.
     */
    public static boolean handleLogin(Scanner scanner) {
        User user = authenticate(scanner);
        if (user == null) {
            return true;
        }

        if (user.isAdmin()) {
            return Admin.showMenu(scanner, user);
        }
        return Home.showMenu(scanner, user);
    }
}
