package com.supermarket;

import java.util.Scanner;

/**
 * Application entry point for the console-based Supermarket Stock Management System.
 */
public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                System.out.println();
                System.out.println("====================================");
                System.out.println("  SUPERMARKET STOCK MANAGEMENT CLI");
                System.out.println("====================================");
                System.out.println("1. Login");
                System.out.println("2. Sign Up (Staff)");
                System.out.println("3. Exit");
                System.out.println();

                int choice = InputUtil.readIntInRange(scanner, "Enter your choice: ", 1, 3);
                switch (choice) {
                    case 1:
                        running = Login.handleLogin(scanner);
                        break;
                    case 2:
                        Signup.registerUser(scanner);
                        break;
                    case 3:
                        System.out.println("Thank you for using Supermarket Stock Management System. Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Please enter 1, 2, or 3.");
                }
            }
        }
    }
}
