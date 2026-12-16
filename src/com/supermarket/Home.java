package com.supermarket;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Staff Home Menu and shared inventory browsing/checking operations.
 */
public final class Home {
    private Home() {
    }

    /**
     * Displays the Staff Home Menu loop.
     *
     * @return true on Logout (return to main menu), false on Exit (terminate application).
     */
    public static boolean showMenu(Scanner scanner, User currentUser) {
        while (true) {
            System.out.println();
            System.out.println("====================================");
            System.out.println("     SUPERMARKET STOCK MANAGEMENT");
            System.out.println("====================================");
            System.out.println("Logged in as: " + currentUser.getName() + " [" + currentUser.getRole() + "]");
            System.out.println("1. View Products");
            System.out.println("2. Search Product");
            System.out.println("3. Check Stock Availability");
            System.out.println("4. View Low Stock Products");
            System.out.println("5. Logout");
            System.out.println("6. Exit");
            System.out.println();

            int choice = InputUtil.readIntInRange(scanner, "Enter your choice: ", 1, 6);
            switch (choice) {
                case 1:
                    ProductDAO.displayAllProducts();
                    break;
                case 2:
                    ProductDAO.searchAndDisplayProducts(scanner);
                    break;
                case 3:
                    checkStockAvailability(scanner);
                    break;
                case 4:
                    ProductDAO.displayLowStockProducts();
                    break;
                case 5:
                    System.out.println("Logging out of " + currentUser.getUsername() + "...");
                    return true;
                case 6:
                    System.out.println("Exiting Supermarket Stock Management System. Goodbye!");
                    return false;
                default:
                    System.out.println("Invalid choice. Please select an option from 1 to 6.");
            }
        }
    }

    /**
     * Checks and prints stock availability for a product looked up by ID or name/category keyword.
     */
    public static void checkStockAvailability(Scanner scanner) {
        String query = InputUtil.readNonEmptyString(scanner, "Enter Product ID or Product Name to check stock: ");
        try {
            List<Product> matches = ProductDAO.searchProducts(query);
            if (matches.isEmpty()) {
                System.out.println("No product found matching '" + query + "'.");
                return;
            }

            System.out.println();
            System.out.println("---- Stock Availability ----");
            for (Product product : matches) {
                String availability = product.getQuantity() > 0
                        ? "AVAILABLE (" + product.getQuantity() + " units in stock)"
                        : "UNAVAILABLE (Out of stock)";
                System.out.printf("ID: %d | Name: %s | Category: %s | Price: %.2f | Reorder Level: %d | Status: %s -> %s%n",
                        product.getProductId(),
                        product.getProductName(),
                        product.getCategory(),
                        product.getPrice(),
                        product.getReorderLevel(),
                        product.getStockStatus(),
                        availability);
            }
        } catch (SQLException e) {
            System.out.println("Database error while checking stock availability: " + e.getMessage());
        }
    }
}
