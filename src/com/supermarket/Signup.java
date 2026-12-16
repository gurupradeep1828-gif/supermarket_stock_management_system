package com.supermarket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Handles staff user registration (Sign Up).
 * Requires valid ADMIN password authorization before creating a STAFF account
 * with a salted PBKDF2 password hash.
 */
public final class Signup {
    private static final String ADMIN_ROLE = "ADMIN";
    private static final String DEFAULT_ROLE = "STAFF";
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]{3,30}$");

    private Signup() {
    }

    /**
     * Runs the interactive Sign Up flow using the provided Scanner.
     */
    public static void registerUser(Scanner scanner) {
        System.out.println();
        System.out.println("====================================");
        System.out.println("          USER SIGN UP");
        System.out.println("====================================");
        System.out.println("Note: Admin authorization is required to create a new STAFF account.");

        try {
            if (!verifyAdminAuthorization(scanner)) {
                return;
            }

            String fullName = readValidFullName(scanner);
            String username = readValidUsername(scanner);

            if (usernameExists(username)) {
                System.out.println("Registration failed: Username '" + username + "' is already taken.");
                return;
            }

            String password = readConfirmedPassword(scanner);
            String passwordHash = PasswordUtil.hashPassword(password);

            if (insertStaffUser(fullName, username, passwordHash)) {
                System.out.println("Registration successful! A STAFF account has been created for '" + username + "'.");
                System.out.println("You can now log in using your credentials.");
            } else {
                System.out.println("Registration failed. Please try again.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Registration failed: Username is already taken.");
        } catch (SQLException e) {
            System.out.println("Database error during registration: " + e.getMessage());
        }
    }

    /**
     * Prompts for an ADMIN password and verifies it against ADMIN accounts in the users table.
     */
    private static boolean verifyAdminAuthorization(Scanner scanner) throws SQLException {
        String adminPassword = InputUtil.readNonEmptyString(
                scanner, "Enter Admin password to authorize registration: ");

        String sql = "SELECT password_hash FROM users WHERE role = ?";
        boolean hasAdminAccount = false;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ADMIN_ROLE);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasAdminAccount = true;
                    String adminHash = rs.getString("password_hash");
                    if (PasswordUtil.verifyPassword(adminPassword, adminHash)) {
                        System.out.println("Admin authorization verified.");
                        return true;
                    }
                }
            }
        }

        if (!hasAdminAccount) {
            System.out.println("Registration unavailable: No ADMIN account found in the database.");
        } else {
            System.out.println("Authorization failed: Invalid Admin password. Only an Admin can create a STAFF account.");
        }
        return false;
    }

    /**
     * Checks whether a username already exists in the users table.
     */
    public static boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Inserts a new user with the STAFF role enforced by the server-side query.
     */
    private static boolean insertStaffUser(String name, String username, String passwordHash) throws SQLException {
        String sql = "INSERT INTO users (name, username, password_hash, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, username);
            ps.setString(3, passwordHash);
            ps.setString(4, DEFAULT_ROLE);
            return ps.executeUpdate() > 0;
        }
    }

    private static String readValidFullName(Scanner scanner) {
        while (true) {
            String name = InputUtil.readNonEmptyString(scanner, "Enter full name: ");
            if (name.length() >= 2 && name.length() <= 100) {
                return name;
            }
            System.out.println("Full name must be between 2 and 100 characters.");
        }
    }

    private static String readValidUsername(Scanner scanner) {
        while (true) {
            String username = InputUtil.readNonEmptyString(scanner, "Enter username: ").toLowerCase();
            if (USERNAME_PATTERN.matcher(username).matches()) {
                return username;
            }
            System.out.println("Username must be 3-30 characters and contain only letters, digits, '.', '_', or '-'.");
        }
    }

    private static String readConfirmedPassword(Scanner scanner) {
        while (true) {
            String password = InputUtil.readNonEmptyString(scanner, "Enter password (min " + MIN_PASSWORD_LENGTH + " chars): ");
            if (password.length() < MIN_PASSWORD_LENGTH) {
                System.out.println("Password must be at least " + MIN_PASSWORD_LENGTH + " characters long.");
                continue;
            }
            String confirmPassword = InputUtil.readNonEmptyString(scanner, "Confirm password: ");
            if (!password.equals(confirmPassword)) {
                System.out.println("Passwords do not match. Please try again.");
                continue;
            }
            return password;
        }
    }
}
