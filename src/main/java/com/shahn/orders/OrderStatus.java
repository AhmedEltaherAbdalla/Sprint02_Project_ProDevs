package com.shahn.orders;

public enum OrderStatus {
    NEW, PAID, SHIPPED, DELIVERED, CANCELLED;

    public boolean canMoveTo(OrderStatus target) {
        return switch (this) {
            case NEW -> target == PAID || target == CANCELLED;
            case PAID -> target == SHIPPED || target == CANCELLED;
            case SHIPPED -> target == DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }

    // Importer uses this: handles spaces and small letters
    public static OrderStatus parse(String text) {
        String clean = text == null ? "" : text.trim();
        for (OrderStatus s : values()) {
            if (s.name().equalsIgnoreCase(clean)) {
                return s;
            }
        }
        
        throw new IllegalArgumentException("Unknown status: " + clean);
    }
}
