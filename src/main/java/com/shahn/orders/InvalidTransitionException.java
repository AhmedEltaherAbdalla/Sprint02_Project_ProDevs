package com.shahn.orders;

public class InvalidTransitionException extends RuntimeException {
    public InvalidTransitionException(String orderId, OrderStatus from, OrderStatus to) {
        super("Cannot move " + orderId + " from " + from + " to " + to);
    }
}