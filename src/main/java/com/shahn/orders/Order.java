package com.shahn.orders;

public record Order(String id, Customer customer, String sku, int quantity, OrderStatus status, long total) {

    public Order {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Order id must not be blank");
        
        if (customer == null)
            throw new IllegalArgumentException("Customer must not be null");
        
        if (sku == null || sku.isBlank())
            throw new IllegalArgumentException("SKU must not be blank");
        
        if (quantity <= 0)
            throw new IllegalArgumentException("Quantity must be positive: " + quantity);
        
        if (status == null)
            throw new IllegalArgumentException("Status must not be null");
        
        if (total < 0)
            throw new IllegalArgumentException("Total must not be negative: " + total);
    }

    // Records are immutable, so a "move" returns a NEW order
    public Order moveTo(OrderStatus target) {
        if (!status.canMoveTo(target)) {
            throw new InvalidTransitionException(id, status, target);
        }
        
        return new Order(id, customer, sku, quantity, target, total);
    }
}