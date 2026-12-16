package com.supermarket;

import java.math.BigDecimal;

/**
 * Model class representing a product in the supermarket inventory.
 */
public class Product {
    private int productId;
    private String productName;
    private String category;
    private int quantity;
    private BigDecimal price;
    private int reorderLevel;

    public Product() {
    }

    public Product(int productId, String productName, String category, int quantity, BigDecimal price, int reorderLevel) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
        this.reorderLevel = reorderLevel;
    }

    public Product(String productName, String category, int quantity, BigDecimal price, int reorderLevel) {
        this(0, productName, category, quantity, price, reorderLevel);
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    /**
     * Returns a human-readable stock status based on current quantity and reorder level.
     */
    public String getStockStatus() {
        if (quantity <= 0) {
            return "OUT OF STOCK";
        }
        if (quantity <= reorderLevel) {
            return "LOW STOCK";
        }
        return "IN STOCK";
    }
}
