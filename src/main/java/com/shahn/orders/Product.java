
package com.shahn.orders;

public record Product(
        String sku,
        String name,
        Category category,
        long price,
        int stock
) {

    public Product {
        // Validate SKU
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU cannot be empty");
        }
        sku = sku.trim();

        // Validate name
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be empty");
        }
        name = name.trim();

        // Validate category
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        }

        // Validate price
        if (price <= 0) {
            throw new IllegalArgumentException("Product price must be greater than 0");
        }

        // Validate stock
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
    }

    public boolean stockAvailable(int amount) {
        return amount > 0 && stock >= amount;
    }
}
