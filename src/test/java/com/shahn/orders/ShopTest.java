package com.shahn.orders;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShopTest {
    @Test
    void placeOrderDeductsStockAndSavesOrder() {
        Inventory inventory = new Inventory();
        Product product = new Product("SH-101", "Case", Category.CASES, 10000L, 5);
        inventory.save(product.sku(), product);

        Repository<String, Order> orders = new Repository<>();
        Shop shop = new Shop(inventory, orders);

        Order order = sampleOrder("SO-1001", "SH-101", 2, OrderStatus.NEW, 20000L);
        shop.placeOrder(order);

        assertEquals(3, inventory.findById("SH-101").orElseThrow().stock());
        assertEquals(order, orders.findById("SO-1001").orElseThrow());
    }

    @Test
    void placeOrderThrowsOutOfStockWhenInsufficientStock() {
        Inventory inventory = new Inventory();
        Product product = new Product("SH-202", "Charger", Category.CHARGERS, 15000L, 1);
        inventory.save(product.sku(), product);

        Repository<String, Order> orders = new Repository<>();
        Shop shop = new Shop(inventory, orders);

        Order order = sampleOrder("SO-1002", "SH-202", 2, OrderStatus.NEW, 30000L);

        Inventory.OutOfStockException ex = assertThrows(
                Inventory.OutOfStockException.class,
                () -> shop.placeOrder(order)
        );
        assertEquals("Out of stock: SH-202 wants 2, 1 left", ex.getMessage());
        assertEquals(1, inventory.findById("SH-202").orElseThrow().stock());
        assertTrue(orders.findById("SO-1002").isEmpty());
    }

    @Test
    void updateOrderTransitionsStatusAndSaves() {
        Inventory inventory = new Inventory();
        Repository<String, Order> orders = new Repository<>();
        Shop shop = new Shop(inventory, orders);

        Order order = sampleOrder("SO-1003", "SH-101", 1, OrderStatus.NEW, 10000L);
        orders.save(order.id(), order);

        shop.updateOrder("SO-1003", OrderStatus.PAID);

        assertEquals(OrderStatus.PAID, orders.findById("SO-1003").orElseThrow().status());
    }

    @Test
    void updateOrderThrowsOnInvalidTransition() {
        Inventory inventory = new Inventory();
        Repository<String, Order> orders = new Repository<>();
        Shop shop = new Shop(inventory, orders);

        Order delivered = sampleOrder("SO-1001", "SH-101", 1, OrderStatus.DELIVERED, 10000L);
        orders.save(delivered.id(), delivered);

        InvalidTransitionException ex = assertThrows(
                InvalidTransitionException.class,
                () -> shop.updateOrder("SO-1001", OrderStatus.PAID)
        );
        assertEquals("Cannot move SO-1001 from DELIVERED to PAID", ex.getMessage());
    }

    private Order sampleOrder(String id, String sku, int qty, OrderStatus status, long total) {
        Customer customer = new Customer("Omar Khaled", "01012345678", new Money(0L));
        return new Order(id, customer, sku, qty, status, total);
    }
}