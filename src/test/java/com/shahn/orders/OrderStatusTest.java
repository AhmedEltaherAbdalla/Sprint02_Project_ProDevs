package com.shahn.orders;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OrderStatusTest {
    @ParameterizedTest
    @CsvSource({"NEW,PAID,true", "NEW,CANCELLED,true", "NEW,SHIPPED,false",
            "PAID,SHIPPED,true", "PAID,CANCELLED,true", "PAID,NEW,false",
            "SHIPPED,DELIVERED,true", "SHIPPED,CANCELLED,false",
            "DELIVERED,PAID,false", "DELIVERED,CANCELLED,false",
            "CANCELLED,NEW,false"})
    void allowedMoves(OrderStatus from, OrderStatus to, boolean allowed) {
        Assertions.assertEquals(allowed, from.canMoveTo(to));
    }

    @Test
    void parseIgnoresSpacesAndCase() {
        Assertions.assertEquals(OrderStatus.PAID, OrderStatus.parse("  paid "));
    }

    @Test
    void parseRejectsUnknownStatus() {
        var ex = Assertions.assertThrows(IllegalArgumentException.class, () -> OrderStatus.parse("RETURNED"));
        Assertions.assertEquals("Unknown status: RETURNED", ex.getMessage());
    }
}
