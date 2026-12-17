package com.shahn.orders;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class OrderTest {
    private final Customer omar = new Customer("Omar Khaled", "01198765432");

    @Test
    void zeroQuantityIsRejectedWithMessage() {
        var ex = Assertions.assertThrows(IllegalArgumentException.class,
                () -> new Order("SO-1", omar, "SH-101", 0, OrderStatus.NEW, 100));
        Assertions.assertEquals("Quantity must be positive: 0", ex.getMessage());
    }

    @Test
    void quantityOneIsAccepted() {
        Assertions.assertDoesNotThrow(() -> new Order("SO-1", omar, "SH-101", 1, OrderStatus.NEW, 100));
    }

    @Test
    void deliveredOrderCannotMoveToPaid() {
        Order o = new Order("SO-1001", omar, "SH-101", 1, OrderStatus.DELIVERED, 100);
        var ex = Assertions.assertThrows(InvalidTransitionException.class, () -> o.moveTo(OrderStatus.PAID));
        Assertions.assertEquals("Cannot move SO-1001 from DELIVERED to PAID", ex.getMessage());
    }

    @Test
    void newOrderMovesToPaid() {
        Order o = new Order("SO-1", omar, "SH-101", 1, OrderStatus.NEW, 100);
        Assertions.assertEquals(OrderStatus.PAID, o.moveTo(OrderStatus.PAID).status());
    }
}
