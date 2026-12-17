
package com.shahn.orders;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    // 1. Create Product with valid data
    @Test
    void shouldCreateProductWhenAllDataIsValid() {
        Product product = new Product(
                "SH-101",
                "Phone Case",
                Category.CASES,
                15000,
                10
        );

        assertEquals("SH-101", product.sku());
        assertEquals("Phone Case", product.name());
        assertEquals(Category.CASES, product.category());
        assertEquals(15000, product.price());
        assertEquals(10, product.stock());
    }

    // 2. Trim SKU and name
    @Test
    void shouldTrimSkuAndName() {
        Product product = new Product(
                " SH-101 ",
                " Phone Case ",
                Category.CASES,
                15000,
                10
        );

        assertEquals("SH-101", product.sku());
        assertEquals("Phone Case", product.name());
    }

    // 3. Reject null SKU
    @Test
    void shouldRejectNullSku() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Product(null, "Phone Case",
                        Category.CASES, 15000, 10)
        );

        assertEquals("SKU cannot be empty", exception.getMessage());
    }

    // 4. Reject blank SKU
    @Test
    void shouldRejectBlankSku() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Product("   ", "Phone Case",
                        Category.CASES, 15000, 10)
        );

        assertEquals("SKU cannot be empty", exception.getMessage());
    }

    // 5. Reject null name
    @Test
    void shouldRejectNullName() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Product("SH-101", null,
                        Category.CASES, 15000, 10)
        );

        assertEquals("Product name cannot be empty", exception.getMessage());
    }

    // 6. Reject blank name
    @Test
    void shouldRejectBlankName() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Product("SH-101", "   ",
                        Category.CASES, 15000, 10)
        );

        assertEquals("Product name cannot be empty", exception.getMessage());
    }

    // 7. Reject null category
    @Test
    void shouldRejectNullCategory() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Product("SH-101", "Phone Case",
                        null, 15000, 10)
        );

        assertEquals("Category cannot be null", exception.getMessage());
    }

    // 8. Reject zero price
    @Test
    void shouldRejectZeroPrice() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Product("SH-101", "Phone Case",
                        Category.CASES, 0, 10)
        );

        assertEquals("Product price must be greater than 0",
                exception.getMessage());
    }

    // 9. Reject negative price
    @Test
    void shouldRejectNegativePrice() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Product("SH-101", "Phone Case",
                        Category.CASES, -100, 10)
        );

        assertEquals("Product price must be greater than 0",
                exception.getMessage());
    }

    // 10. Reject negative stock
    @Test
    void shouldRejectNegativeStock() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Product("SH-101", "Phone Case",
                        Category.CASES, 15000, -1)
        );

        assertEquals("Stock cannot be negative", exception.getMessage());
    }

    // 11. Allow zero stock
    @Test
    void shouldAllowZeroStock() {
        Product product = new Product(
                "SH-101",
                "Phone Case",
                Category.CASES,
                15000,
                0
        );

        assertEquals(0, product.stock());
    }

    // 12. Available when requested amount is less than stock
    @Test
    void shouldReturnTrueWhenRequestedAmountIsLessThanStock() {
        Product product = new Product(
                "SH-101", "Phone Case", Category.CASES, 15000, 10
        );

        assertTrue(product.stockAvailable(5));
    }

    // 13. Available when requested amount equals stock
    @Test
    void shouldReturnTrueWhenRequestedAmountEqualsStock() {
        Product product = new Product(
                "SH-101", "Phone Case", Category.CASES, 15000, 10
        );

        assertTrue(product.stockAvailable(10));
    }

    // 14. Not available when requested amount exceeds stock
    @Test
    void shouldReturnFalseWhenRequestedAmountExceedsStock() {
        Product product = new Product(
                "SH-101", "Phone Case", Category.CASES, 15000, 10
        );

        assertFalse(product.stockAvailable(11));
    }

    // 15. Reject zero requested amount
    @Test
    void shouldReturnFalseWhenRequestedAmountIsZero() {
        Product product = new Product(
                "SH-101", "Phone Case", Category.CASES, 15000, 10
        );

        assertFalse(product.stockAvailable(0));
    }

    // 16. Reject negative requested amount
    @Test
    void shouldReturnFalseWhenRequestedAmountIsNegative() {
        Product product = new Product(
                "SH-101", "Phone Case", Category.CASES, 15000, 10
        );

        assertFalse(product.stockAvailable(-1));
    }

    // 17. No stock means no positive amount is available
    @Test
    void shouldReturnFalseWhenStockIsZero() {
        Product product = new Product(
                "SH-101", "Phone Case", Category.CASES, 15000, 0
        );

        assertFalse(product.stockAvailable(1));
    }
}
