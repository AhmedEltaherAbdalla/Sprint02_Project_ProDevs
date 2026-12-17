package com.shahn.orders;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class DayReportTest {

    @Test
    void calculatesReportFromTestResourcesFixture() throws IOException {
        Repository<String, Product> products = loadProducts("/test_products.csv");
        List<Order> orders = loadOrders("/test_orders.csv", products);

        DayReport report = new DayReport(orders, products);

        EnumMap<Category, Long> byCategory = report.revenueByCategory();
        assertEquals(4, byCategory.size());
        assertEquals(50_000L, byCategory.get(Category.CASES));
        assertEquals(150_000L, byCategory.get(Category.CHARGERS));
        assertEquals(100_000L, byCategory.get(Category.AUDIO));
        assertEquals(50_000L, byCategory.get(Category.CABLES));

        assertEquals(350_000L, report.totalRevenue());
        assertEquals(5, report.uniqueCustomerCount());

        List<DayReport.CustomerSpend> top = report.topCustomers();
        assertEquals(3, top.size());
        assertEquals("01033333333", top.get(0).customer().phoneNumber());
        assertEquals(150_000L, top.get(0).totalPiastres());
        // Tie-break at 100,000: 01011111111 before 01022222222
        assertEquals("01011111111", top.get(1).customer().phoneNumber());
        assertEquals(100_000L, top.get(1).totalPiastres());
        assertEquals("01022222222", top.get(2).customer().phoneNumber());
        assertEquals(100_000L, top.get(2).totalPiastres());

        Queue<Order> open = report.openOrders();
        assertEquals(4, open.size());
        assertEquals(List.of("SO-2", "SO-3", "SO-4", "SO-5"),
                open.stream().map(Order::id).toList());

        assertTrue(report.format().contains("EGP 3,500.00"));
    }

    private static Repository<String, Product> loadProducts(String resourcePath) throws IOException {
        Repository<String, Product> repo = new Repository<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(DayReportTest.class.getResourceAsStream(resourcePath)),
                StandardCharsets.UTF_8))) {
            reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split(",");
                Product product = new Product(
                        parts[0].trim(),
                        parts[1].trim(),
                        Category.valueOf(parts[2].trim()),
                        Long.parseLong(parts[3].trim()),
                        Integer.parseInt(parts[4].trim())
                );
                repo.save(product.sku(), product);
            }
        }
        return repo;
    }

    private static List<Order> loadOrders(String resourcePath, Repository<String, Product> products) throws IOException {
        List<Order> orders = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(DayReportTest.class.getResourceAsStream(resourcePath)),
                StandardCharsets.UTF_8))) {
            reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split(",");
                Customer customer = new Customer(parts[2].trim(), parts[1].trim());
                String sku = parts[3].trim();
                int qty = Integer.parseInt(parts[4].trim());
                OrderStatus status = OrderStatus.parse(parts[5].trim());
                long unitPrice = products.findById(sku).orElseThrow().price();
                orders.add(new Order(parts[0].trim(), customer, sku, qty, status, unitPrice * qty));
            }
        }
        return orders;
    }
}
