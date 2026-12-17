
package com.shahn.orders;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MoneyTest {

    @Test
    void shouldConvertAmountToEgpString() {
        Money money = new Money(25000);

        assertEquals("EGP 250.00", money.toEgpString());
    }

    @Test
    void shouldAdjustAmountCorrectly() {
        Money money = new Money(25000);

        Money result = money.adjust(-500);

        assertEquals(24500, result.amount());
    }

}
