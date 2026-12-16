package com.supermarket;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * Admin Dashboard and privileged inventory/user management operations.
 */
public final class Admin {
    private Admin() {
    }

    /**
     * Displays the Admin Dashboard loop.
     *
     * @return true on Logout (return to main menu), false on Exit (terminate application).
     */
    public static boolean showMenu(Scanner scanner, User currentUser) {
        while (true) {
            System.out.println();
            System.out.println("====================================");
            System.out.println("          ADMIN DASHBOARD");
            System.out.println("====================================");
            System.out.println("Logged in as: " + currentUser.getName() + " [" + currentUser.getRole() + "]");
            System.out.println("1. Add New Product");
            System.out.println("2. View All Products");
            System.out.println("3. Search Product");
            System.out.println("4. Update Product");
            System.out.println("5. Delete Product");
            System.out.println("6. View Low Stock Products");
            System.out.println("7. View Out-of-Stock Products");
            System.out.println("8. View All Registered Users");
            System.out.println("9. Logout");
            System.out.println("10. Exit");
            System.out.println();

            int choice = InputUtil.readIntInRange(scanner, "Enter your choice: ", 1, 10);
            switch (choice) {
                case 1:
                    addNewProduct(scanner);
                    break;
                case 2:
                    ProductDAO.displayAllProducts();
                    break;
                case 3:
                    ProductDAO.searchAndDisplayProducts(scanner);
                    break;
                case 4:
                    updateProduct(scanner);
                    break;
                case 5:
                    deleteProduct(scanner);
                    break;
                case 6:
                    ProductDAO.displayLowStockProducts();
                    break;
                case 7:
                    ProductDAO.displayOutOfStockProducts();
                    break;
                case 8:
                    viewAllRegisteredUsers();
                    break;
                case 9:
                    System.out.println("Logging out of " + currentUser.getUsername() + "...");
                    return true;
                case 10:
                    System.out.println("Exiting Supermarket Stock Management System. Goodbye!");
                    return false;
                default:
                    System.out.println("Invalid choice. Please select an option from 1 to 10.");
            }
        }
    }

    private static void addNewProduct(Scanner scanner) {
        System.out.println();
        System.out.println("---- Add New Product ----");
        String name = InputUtil.readNonEmptyString(scanner, "Enter product name: ");
        String category = InputUtil.readNonEmptyString(scanner, "Enter category: ");
        int quantity = InputUtil.readNonNegativeInt(scanner, "Enter initial stock quantity (>= 0): ");
        BigDecimal price = InputUtil.readPositivePrice(scanner, "Enter unit price (> 0): ");
        int reorderLevel = InputUtil.readNonNegativeInt(scanner, "Enter reorder level (>= 0): ");

        Product product = new Product(name, category, quantity, price, reorderLevel);
        try {
            int generatedId = ProductDAO.addProduct(product);
            if (generatedId > 0) {
                System.out.println("Product added successfully with Product ID: " + generatedId);
            } else {
                System.out.println("Failed to add product.");
            }
        } catch (SQLException e) {
            System.out.println("Database error while adding product: " + e.getMessage());
        }
    }

    private static void updateProduct(Scanner scanner) {
        System.out.println();
        System.out.println("---- Update Product ----");
        int productId = InputUtil.readPositiveInt(scanner, "Enter Product ID to update: ");

        try {
            Product existing = ProductDAO.findById(productId);
            if (existing == null) {
                System.out.println("No product found with ID: " + productId);
                return;
            }

            printSingleProductSummary(existing);
            System.out.println("Choose update mode:");
            System.out.println("1. Update Stock Quantity Only");
            System.out.println("2. Update All Product Details");
            System.out.println("3. Cancel");

            int mode = InputUtil.readIntInRange(scanner, "Enter choice: ", 1, 3);
            if (mode == 3) {
                System.out.println("Update cancelled.");
                return;
            }

            if (mode == 1) {
                int newQty = InputUtil.readNonNegativeInt(scanner, "Enter new stock quantity (>= 0): ");
                if (ProductDAO.updateStockQuantity(productId, newQty)) {
                    System.out.println("Stock quantity updated successfully to " + newQty + ".");
                } else {
                    System.out.println("Failed to update stock quantity.");
                }
                return;
            }

            String newName = InputUtil.readOptionalString(scanner,
                    "Enter new product name (leave blank to keep '" + existing.getProductName() + "'): ");
            if (!newName.isEmpty()) {
                existing.setProductName(newName);
            }

            String newCategory = InputUtil.readOptionalString(scanner,
                    "Enter new category (leave blank to keep '" + existing.getCategory() + "'): ");
            if (!newCategory.isEmpty()) {
                existing.setCategory(newCategory);
            }

            int newQuantity = InputUtil.readNonNegativeInt(scanner,
                    "Enter new quantity (current: " + existing.getQuantity() + "): ");
            existing.setQuantity(newQuantity);

            BigDecimal newPrice = InputUtil.readPositivePrice(scanner,
                    "Enter new price (current: " + existing.getPrice() + "): ");
            existing.setPrice(newPrice);

            int newReorder = InputUtil.readNonNegativeInt(scanner,
                    "Enter new reorder level (current: " + existing.getReorderLevel() + "): ");
            existing.setReorderLevel(newReorder);

            if (ProductDAO.updateProduct(existing)) {
                System.out.println("Product ID " + productId + " updated successfully.");
            } else {
                System.out.println("Failed to update product.");
            }
        } catch (SQLException e) {
            System.out.println("Database error while updating product: " + e.getMessage());
        }
    }

    private static void deleteProduct(Scanner scanner) {
        System.out.println();
        System.out.println("---- Delete Product ----");
        int productId = InputUtil.readPositiveInt(scanner, "Enter Product ID to delete: ");

        try {
            Product existing = ProductDAO.findById(productId);
            if (existing == null) {
                System.out.println("No product found with ID: " + productId);
                return;
            }

            printSingleProductSummary(existing);
            if (!InputUtil.readConfirmation(scanner, "Are you sure you want to delete this product?")) {
                System.out.println("Deletion cancelled.");
                return;
            }

            if (ProductDAO.deleteProduct(productId)) {
                System.out.println("Product ID " + productId + " deleted successfully.");
            } else {
                System.out.println("Failed to delete product.");
            }
        } catch (SQLException e) {
            System.out.println("Database error while deleting product: " + e.getMessage());
        }
    }

    private static void viewAllRegisteredUsers() {
        String sql = "SELECT user_id, name, username, role, created_at FROM users ORDER BY user_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println();
            System.out.println("====================================================================================");
            System.out.println("  REGISTERED USERS");
            System.out.println("====================================================================================");
            System.out.printf("%-5s | %-22s | %-18s | %-8s | %-20s%n",
                    "ID", "Full Name", "Username", "Role", "Created At");
            System.out.println("------------------------------------------------------------------------------------");

            int count = 0;
            while (rs.next()) {
                count++;
                System.out.printf("%-5d | %-22s | %-18s | %-8s | %-20s%n",
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getTimestamp("created_at"));
            }

            if (count == 0) {
                System.out.println("  No users registered.");
            }
            System.out.println("====================================================================================");
            System.out.println("Total users: " + count);
        } catch (SQLException e) {
            System.out.println("Database error while fetching registered users: " + e.getMessage());
        }
    }

    private static void printSingleProductSummary(Product product) {
        System.out.printf("Current -> ID: %d | Name: %s | Category: %s | Qty: %d | Price: %.2f | Reorder: %d | Status: %s%n",
                product.getProductId(),
                product.getProductName(),
                product.getCategory(),
                product.getQuantity(),
                product.getPrice(),
                product.getReorderLevel(),
                product.getStockStatus());
    }
}
