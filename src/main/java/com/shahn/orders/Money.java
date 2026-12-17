
package com.shahn.orders;

import java.util.Locale;

public record Money(long amount) {

    public Money adjust(long amount) {
        return new Money(this.amount + amount);
    }

    public String toEgpString() {
        return String.format(
                Locale.US,
                "EGP %,d.%02d",
                amount / 100,
                Math.abs(amount % 100)
        );
    }
}
