package com.supermarket;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Shared Data Access Object and console presentation helpers for Product inventory operations.
 * Used by both Home (STAFF) and Admin (ADMIN) modules to avoid duplicating SQL or display logic.
 */
public final class ProductDAO {
    private static final String SELECT_COLUMNS =
            "SELECT product_id, product_name, category, quantity, price, reorder_level FROM products ";

    private ProductDAO() {
    }

    /**
     * Fetches all products ordered by product_id.
     */
    public static List<Product> getAllProducts() throws SQLException {
        String sql = SELECT_COLUMNS + "ORDER BY product_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return mapProducts(rs);
        }
    }

    /**
     * Searches products matching a keyword in product_name or category, or by exact product_id if numeric.
     */
    public static List<Product> searchProducts(String keyword) throws SQLException {
        Integer idMatch = parsePositiveId(keyword);
        String sql = idMatch != null
                ? SELECT_COLUMNS + "WHERE product_id = ? OR LOWER(product_name) LIKE ? OR LOWER(category) LIKE ? ORDER BY product_id ASC"
                : SELECT_COLUMNS + "WHERE LOWER(product_name) LIKE ? OR LOWER(category) LIKE ? ORDER BY product_id ASC";

        String pattern = "%" + keyword.toLowerCase() + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            if (idMatch != null) {
                ps.setInt(idx++, idMatch);
            }
            ps.setString(idx++, pattern);
            ps.setString(idx, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                return mapProducts(rs);
            }
        }
    }

    /**
     * Finds a single product by its primary key product_id, or returns null if not found.
     */
    public static Product findById(int productId) throws SQLException {
        String sql = SELECT_COLUMNS + "WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    /**
     * Fetches products whose quantity is at or below reorder_level.
     */
    public static List<Product> getLowStockProducts() throws SQLException {
        String sql = SELECT_COLUMNS + "WHERE quantity <= reorder_level ORDER BY quantity ASC, product_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return mapProducts(rs);
        }
    }

    /**
     * Fetches products with zero quantity in stock.
     */
    public static List<Product> getOutOfStockProducts() throws SQLException {
        String sql = SELECT_COLUMNS + "WHERE quantity = 0 ORDER BY product_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return mapProducts(rs);
        }
    }

    /**
     * Inserts a new product and returns the generated product_id (or -1 if insertion failed).
     */
    public static int addProduct(Product product) throws SQLException {
        String sql = "INSERT INTO products (product_name, category, quantity, price, reorder_level) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, product.getProductName());
            ps.setString(2, product.getCategory());
            ps.setInt(3, product.getQuantity());
            ps.setBigDecimal(4, product.getPrice());
            ps.setInt(5, product.getReorderLevel());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        product.setProductId(id);
                        return id;
                    }
                }
            }
            return -1;
        }
    }

    /**
     * Updates all editable columns of an existing product identified by productId.
     */
    public static boolean updateProduct(Product product) throws SQLException {
        String sql = "UPDATE products SET product_name = ?, category = ?, quantity = ?, price = ?, reorder_level = ? "
                + "WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, product.getProductName());
            ps.setString(2, product.getCategory());
            ps.setInt(3, product.getQuantity());
            ps.setBigDecimal(4, product.getPrice());
            ps.setInt(5, product.getReorderLevel());
            ps.setInt(6, product.getProductId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Updates only the stock quantity of an existing product.
     */
    public static boolean updateStockQuantity(int productId, int newQuantity) throws SQLException {
        String sql = "UPDATE products SET quantity = ? WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newQuantity);
            ps.setInt(2, productId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Deletes a product by product_id. Returns true if a row was removed.
     */
    public static boolean deleteProduct(int productId) throws SQLException {
        String sql = "DELETE FROM products WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Interactive helper to view all products in a formatted table.
     */
    public static void displayAllProducts() {
        try {
            List<Product> products = getAllProducts();
            printProductTable("ALL PRODUCTS", products);
        } catch (SQLException e) {
            System.out.println("Database error while fetching products: " + e.getMessage());
        }
    }

    /**
     * Interactive helper to search products by ID, name, or category.
     */
    public static void searchAndDisplayProducts(Scanner scanner) {
        String keyword = InputUtil.readNonEmptyString(scanner, "Enter product ID, name, or category to search: ");
        try {
            List<Product> results = searchProducts(keyword);
            printProductTable("SEARCH RESULTS FOR '" + keyword + "'", results);
        } catch (SQLException e) {
            System.out.println("Database error while searching products: " + e.getMessage());
        }
    }

    /**
     * Interactive helper to display low stock products.
     */
    public static void displayLowStockProducts() {
        try {
            List<Product> products = getLowStockProducts();
            printProductTable("LOW STOCK PRODUCTS (Quantity <= Reorder Level)", products);
        } catch (SQLException e) {
            System.out.println("Database error while fetching low stock products: " + e.getMessage());
        }
    }

    /**
     * Interactive helper to display out-of-stock products.
     */
    public static void displayOutOfStockProducts() {
        try {
            List<Product> products = getOutOfStockProducts();
            printProductTable("OUT-OF-STOCK PRODUCTS", products);
        } catch (SQLException e) {
            System.out.println("Database error while fetching out-of-stock products: " + e.getMessage());
        }
    }

    /**
     * Prints a formatted table of products to the console.
     */
    public static void printProductTable(String title, List<Product> products) {
        System.out.println();
        System.out.println("==========================================================================================");
        System.out.println("  " + title);
        System.out.println("==========================================================================================");
        if (products.isEmpty()) {
            System.out.println("  No matching products found.");
            System.out.println("==========================================================================================");
            return;
        }

        System.out.printf("%-5s | %-24s | %-16s | %-8s | %-10s | %-7s | %-12s%n",
                "ID", "Product Name", "Category", "Qty", "Price", "Reorder", "Status");
        System.out.println("------------------------------------------------------------------------------------------");
        for (Product p : products) {
            System.out.printf("%-5d | %-24s | %-16s | %-8d | %-10.2f | %-7d | %-12s%n",
                    p.getProductId(),
                    truncate(p.getProductName(), 24),
                    truncate(p.getCategory(), 16),
                    p.getQuantity(),
                    p.getPrice(),
                    p.getReorderLevel(),
                    p.getStockStatus());
        }
        System.out.println("==========================================================================================");
        System.out.println("Total records: " + products.size());
    }

    private static List<Product> mapProducts(ResultSet rs) throws SQLException {
        List<Product> list = new ArrayList<>();
        while (rs.next()) {
            list.add(mapRow(rs));
        }
        return list;
    }

    private static Product mapRow(ResultSet rs) throws SQLException {
        BigDecimal price = rs.getBigDecimal("price");
        return new Product(
                rs.getInt("product_id"),
                rs.getString("product_name"),
                rs.getString("category"),
                rs.getInt("quantity"),
                price != null ? price : BigDecimal.ZERO,
                rs.getInt("reorder_level")
        );
    }

    private static Integer parsePositiveId(String text) {
        try {
            int val = Integer.parseInt(text.trim());
            return val > 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String truncate(String text, int maxLen) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, maxLen - 3) + "...";
    }
}
