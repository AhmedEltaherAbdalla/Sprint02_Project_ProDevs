package com.shahn.orders;

import java.util.*;

public class DayReport {

    public record CustomerSpend(Customer customer, long totalPiastres) {}

    private final EnumMap<Category, Long> revenueByCategory;
    private final long totalRevenue;
    private final List<CustomerSpend> topCustomers;
    private final Queue<Order> openOrders;
    private final int uniqueCustomerCount;

    public DayReport(Collection<Order> orders, Repository<String, Product> products) {
        this.revenueByCategory = new EnumMap<>(Category.class);
        for (Category category : Category.values()) {
            revenueByCategory.put(category, 0L);
        }

        Map<Customer, Long> spendByCustomer = new HashMap<>();
        Set<String> uniquePhones = new HashSet<>();
        Queue<Order> openQueue = new ArrayDeque<>();
        long total = 0L;

        for (Order order : orders) {
            uniquePhones.add(order.customer().phoneNumber());

            if (isOpen(order.status())) {
                openQueue.add(order);
            }

            if (countsForRevenue(order.status())) {
                Product product = products.findById(order.sku())
                        .orElseThrow(() -> new IllegalArgumentException("Unknown product: " + order.sku()));
                revenueByCategory.merge(product.category(), order.total(), Long::sum);
                total += order.total();
                spendByCustomer.merge(order.customer(), order.total(), Long::sum);
            }
        }

        this.totalRevenue = total;
        this.openOrders = openQueue;
        this.uniqueCustomerCount = uniquePhones.size();

        Comparator<CustomerSpend> bySpendDescThenPhone = Comparator
                .comparingLong(CustomerSpend::totalPiastres)
                .reversed()
                .thenComparing(cs -> cs.customer().phoneNumber());

        this.topCustomers = spendByCustomer.entrySet().stream()
                .map(entry -> new CustomerSpend(entry.getKey(), entry.getValue()))
                .sorted(bySpendDescThenPhone)
                .limit(3)
                .toList();
    }

    private static boolean countsForRevenue(OrderStatus status) {
        return status == OrderStatus.PAID
                || status == OrderStatus.SHIPPED
                || status == OrderStatus.DELIVERED;
    }

    private static boolean isOpen(OrderStatus status) {
        return status == OrderStatus.NEW
                || status == OrderStatus.PAID
                || status == OrderStatus.SHIPPED;
    }

    public EnumMap<Category, Long> revenueByCategory() {
        return new EnumMap<>(revenueByCategory);
    }

    public long totalRevenue() {
        return totalRevenue;
    }

    public List<CustomerSpend> topCustomers() {
        return topCustomers;
    }

    public Queue<Order> openOrders() {
        return new ArrayDeque<>(openOrders);
    }

    public int uniqueCustomerCount() {
        return uniqueCustomerCount;
    }

    public String format() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Shahn Store Day Report ===\n");
        sb.append("Revenue by category:\n");
        for (Map.Entry<Category, Long> entry : revenueByCategory.entrySet()) {
            sb.append("  ").append(entry.getKey()).append(": ")
                    .append(new Money(entry.getValue()).toEgpString()).append("\n");
        }
        sb.append("Total revenue: ").append(new Money(totalRevenue).toEgpString()).append("\n");
        sb.append("Top 3 customers:\n");
        for (int i = 0; i < topCustomers.size(); i++) {
            CustomerSpend cs = topCustomers.get(i);
            sb.append("  ").append(i + 1).append(". ")
                    .append(cs.customer().name()).append(" (").append(cs.customer().phoneNumber()).append(") ")
                    .append(new Money(cs.totalPiastres()).toEgpString()).append("\n");
        }
        sb.append("Open orders (").append(openOrders.size()).append("): ")
                .append(openOrders.stream().map(Order::id).toList()).append("\n");
        sb.append("Unique customers: ").append(uniqueCustomerCount).append("\n");
        return sb.toString();
    }
}
