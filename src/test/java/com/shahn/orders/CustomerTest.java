package com.shahn.orders;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomerTest {
    private static final String PHONE = "01012345678";

    @Test
    void elevenDigitPhoneIsAccepted() {
        Customer c = new Customer("Aya Hassan", PHONE);
        assertEquals(PHONE, c.phoneNumber());
    }

    @Test
    void tenDigitPhoneIsRejectedWithExactMessage() {
        var ex = assertThrows(IllegalArgumentException.class,
                () -> new Customer("Aya Hassan", "0101234567"));
        assertEquals("Phone must be 11 digits: 0101234567", ex.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "123", "0101234567", "010123456789",
            "0101234567a", "abcdefghijk", "010-1234567", "010 12345678"})
    void invalidPhonesAreRejectedWithExactMessage(String phone) {
        var ex = assertThrows(IllegalArgumentException.class,
                () -> new Customer("Aya Hassan", phone));
        assertEquals("Phone must be 11 digits: " + phone, ex.getMessage());
    }

    @Test
    void nullPhoneIsRejected() {
        var ex = assertThrows(IllegalArgumentException.class,
                () -> new Customer("Aya Hassan", null));
        assertEquals("Phone must be 11 digits: null", ex.getMessage());
    }

    @Test
    void spacesAroundPhoneAreTrimmed() {
        assertEquals(PHONE, new Customer("Aya Hassan", "  01012345678 ").phoneNumber());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void blankNameIsRejected(String name) {
        var ex = assertThrows(IllegalArgumentException.class,
                () -> new Customer(name, PHONE));
        assertEquals("Customer name must not be blank", ex.getMessage());
    }

    @Test
    void nullNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Customer(null, PHONE));
    }

    @Test
    void spacesAroundNameAreTrimmed() {
        assertEquals("Aya Hassan", new Customer("  Aya Hassan  ", PHONE).name());
    }

    @Test
    void sameNameInDifferentCaseIsTheSameCustomer() {
        Customer a = new Customer("Aya Hassan", PHONE);
        Customer b = new Customer("aya hassan", PHONE);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void extraSpacesInNameStillMeanTheSameCustomer() {
        Customer a = new Customer("Aya Hassan", PHONE);
        Customer b = new Customer("   Aya    Hassan  ", PHONE);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void totallyDifferentNamesWithTheSamePhoneAreEqual() {
        assertEquals(new Customer("Aya Hassan", PHONE), new Customer("Someone Else", PHONE));
    }

    @Test
    void differentPhonesAreDifferentCustomers() {
        assertNotEquals(new Customer("Aya Hassan", "01012345678"),
                new Customer("Aya Hassan", "01012345679"));
    }

    @Test
    void customerIsNotEqualToNullOrToAnotherType() {
        Customer c = new Customer("Aya Hassan", PHONE);
        assertNotEquals(null, c);
        assertNotEquals("Aya Hassan", c);
    }

    @Test
    void hashSetKeepsOneEntryPerPhone() {
        Set<Customer> customers = new HashSet<>();
        customers.add(new Customer("Aya Hassan", PHONE));
        customers.add(new Customer("aya hassan", PHONE));
        customers.add(new Customer("Omar Khaled", "01198765432"));
        assertEquals(2, customers.size());
    }

    @Test
    void maskedPhoneHidesTheMiddleDigits() {
        assertEquals("011****5432", new Customer("Omar Khaled", "01198765432").getMasked());
    }

    @Test
    void maskedPhoneKeepsTheSameLengthAndNeverShowsTheFullNumber() {
        Customer c = new Customer("Aya Hassan", PHONE);
        assertEquals(11, c.getMasked().length());
        assertNotEquals(PHONE, c.getMasked());
    }

    @Test
    void newCustomerStartsWithZeroBalance() {
        assertEquals(0, new Customer("Aya Hassan", PHONE).balance().amount());
    }

    @Test
    void canAffordIsTrueUpToTheExactBalance() {   // boundary: exactly the balance, then one more
        Customer c = new Customer("Aya Hassan", PHONE, new Money(1000));
        assertTrue(c.canAfford(1000));
        assertFalse(c.canAfford(1001));
    }

    @Test
    void negativeBalanceIsRejected() {
        var ex = assertThrows(IllegalArgumentException.class,
                () -> new Customer("Aya Hassan", PHONE, new Money(-1)));
        assertEquals("Balance must not be negative: -1", ex.getMessage());
    }

    @Test
    void nullBalanceIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Customer("Aya Hassan", PHONE, null));
    }

    @Test
    void balanceDoesNotChangeWhoTheCustomerIs() {
        assertEquals(new Customer("Aya Hassan", PHONE, new Money(0)),
                new Customer("Aya Hassan", PHONE, new Money(5000)));
    }

    @Test
    void topUpAddsToTheBalanceAndLeavesTheOriginalUnchanged() {
        Customer before = new Customer("Aya Hassan", PHONE, new Money(1000));
        Customer after = before.topUp(500);
        assertEquals(1500, after.balance().amount());
        assertEquals(1000, before.balance().amount());
    }

    @Test
    void payTakesMoneyFromTheBalance() {
        Customer after = new Customer("Aya Hassan", PHONE, new Money(1000)).pay(400);
        assertEquals(600, after.balance().amount());
    }

    @Test
    void payingExactlyTheBalanceLeavesZero() {   // boundary
        Customer after = new Customer("Aya Hassan", PHONE, new Money(1000)).pay(1000);
        assertEquals(0, after.balance().amount());
    }

    @Test
    void payingOneMoreThanTheBalanceIsRejectedWithExactMessage() {   // boundary
        Customer c = new Customer("Aya Hassan", PHONE, new Money(1000));
        var ex = assertThrows(IllegalStateException.class, () -> c.pay(1001));
        assertEquals("Insufficient balance: needs 1001, has 1000", ex.getMessage());
        assertEquals(1000, c.balance().amount());
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -5})
    void payAndTopUpRejectAmountsThatAreNotPositive(long amount) {
        Customer c = new Customer("Aya Hassan", PHONE, new Money(1000));
        var payEx = assertThrows(IllegalArgumentException.class, () -> c.pay(amount));
        var topUpEx = assertThrows(IllegalArgumentException.class, () -> c.topUp(amount));
        assertEquals("Amount must be positive: " + amount, payEx.getMessage());
        assertEquals("Amount must be positive: " + amount, topUpEx.getMessage());
    }

    @Test
    void aCustomerWhoPaidIsStillTheSameCustomer() {
        Customer before = new Customer("Aya Hassan", PHONE, new Money(1000));
        assertEquals(before, before.pay(100));
    }
}