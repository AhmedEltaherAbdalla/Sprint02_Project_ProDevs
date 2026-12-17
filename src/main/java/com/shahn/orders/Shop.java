package com.shahn.orders;

import java.util.Objects;

public record Shop(Inventory inventory, Repository<String, Order> orders) {
    public Shop {
        Objects.requireNonNull(inventory, "inventory must not be null");
        Objects.requireNonNull(orders, "orders must not be null");
    }

    public void placeOrder(Order order) {
        Objects.requireNonNull(order, "order must not be null");
        if(order.status()!=OrderStatus.CANCELLED)
            inventory.take(order.sku(), order.quantity());
        orders.save(order.id(), order);
    }

    public void updateOrder(String orderId, OrderStatus status) {
        Order current = orders.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        Order next = current.moveTo(status);
        orders.save(orderId, next);
    }
}
