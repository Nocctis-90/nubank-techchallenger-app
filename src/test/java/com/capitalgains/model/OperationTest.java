package com.capitalgains.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Operation class.
 */
class OperationTest {

    @Test
    @DisplayName("Operation should calculate total value correctly")
    void shouldCalculateTotalValue() {
        Operation operation = new Operation(
                OperationType.BUY,
                new BigDecimal("10.00"),
                100);

        BigDecimal totalValue = operation.getTotalValue();

        assertEquals(new BigDecimal("1000.00"), totalValue);
    }

    @Test
    @DisplayName("isBuy should return true for BUY operations")
    void isBuyShouldReturnTrueForBuyOperations() {
        Operation operation = new Operation(OperationType.BUY, BigDecimal.TEN, 100);

        assertTrue(operation.isBuy());
        assertFalse(operation.isSell());
    }

    @Test
    @DisplayName("isSell should return true for SELL operations")
    void isSellShouldReturnTrueForSellOperations() {
        Operation operation = new Operation(OperationType.SELL, BigDecimal.TEN, 100);

        assertTrue(operation.isSell());
        assertFalse(operation.isBuy());
    }

    @Test
    @DisplayName("Operation should calculate large total values correctly")
    void shouldCalculateLargeTotalValue() {
        Operation operation = new Operation(
                OperationType.SELL,
                new BigDecimal("50.00"),
                10000);

        BigDecimal totalValue = operation.getTotalValue();

        assertEquals(new BigDecimal("500000.00"), totalValue);
    }
}
