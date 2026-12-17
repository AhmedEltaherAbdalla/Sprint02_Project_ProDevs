package com.shahn.orders;

public record Customer(String name, String phoneNumber, Money balance) {

    public Customer(String name, String phoneNumber) {
        this(name, phoneNumber, new Money(0));
    }

    public Customer {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Customer name must not be blank");
        }

        phoneNumber = (phoneNumber == null) ? null : phoneNumber.trim();
        if (phoneNumber == null || !phoneNumber.matches("\\d{11}")) {
            throw new IllegalArgumentException("Phone must be 11 digits: " + phoneNumber);
        }

        if (balance == null) {
            throw new IllegalArgumentException("Balance must not be null");
        }
        
        if (balance.amount() < 0) {
            throw new IllegalArgumentException("Balance must not be negative: " + balance.amount());
        }
    }

    public boolean canAfford(long amount) {
        return balance.amount() >= amount;
    }

    // Records are immutable, so pay and topUp return a NEW customer with the new balance
    public Customer pay(long amount) {
        requirePositive(amount);
        if (!canAfford(amount)) {
            throw new IllegalStateException("Insufficient balance: needs " + amount + ", has " + balance.amount());
        }
        
        return new Customer(name, phoneNumber, balance.adjust(-amount));
    }

    public Customer topUp(long amount) {
        requirePositive(amount);
        return new Customer(name, phoneNumber, balance.adjust(amount));
    }

    private static void requirePositive(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive: " + amount);
        }
    }

    public String getMasked() {
        return phoneNumber.substring(0, 3) + "****" + phoneNumber.substring(7);
    }

    // A customer is identified by the phone number only
    @Override
    public boolean equals(Object other) {
        return other instanceof Customer && this.phoneNumber.equals(((Customer) other).phoneNumber);
    }

    @Override
    public int hashCode() {
        return phoneNumber.hashCode();
    }
}