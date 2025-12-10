package com.capitalgains.service;

import com.capitalgains.model.Operation;
import com.capitalgains.model.OperationType;
import com.capitalgains.model.TaxResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the TaxCalculator service.
 */
class TaxCalculatorTest {

    private TaxCalculator taxCalculator;

    @BeforeEach
    void setUp() {
        taxCalculator = new TaxCalculator();
    }

    private Operation buy(double unitCost, int quantity) {
        return new Operation(OperationType.BUY, new BigDecimal(String.valueOf(unitCost)), quantity);
    }

    private Operation sell(double unitCost, int quantity) {
        return new Operation(OperationType.SELL, new BigDecimal(String.valueOf(unitCost)), quantity);
    }

    @Nested
    @DisplayName("Basic Rules Tests")
    class BasicRulesTests {

        @Test
        @DisplayName("Buy operations should never generate tax")
        void buyOperationsShouldNeverGenerateTax() {
            List<Operation> operations = Arrays.asList(
                    buy(10.00, 10000),
                    buy(25.00, 5000));

            List<TaxResult> results = taxCalculator.calculateTaxes(operations);

            assertEquals(2, results.size());
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(0).getTax()));
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(1).getTax()));
        }

        @Test
        @DisplayName("Sell with total value <= 20000 should not generate tax")
        void sellUnderThresholdShouldNotGenerateTax() {
            List<Operation> operations = Arrays.asList(
                    buy(10.00, 100),
                    sell(15.00, 50));

            List<TaxResult> results = taxCalculator.calculateTaxes(operations);

            assertEquals(2, results.size());
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(0).getTax()));
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(1).getTax()));
        }

        @Test
        @DisplayName("Sell with profit above threshold should generate 20% tax")
        void sellAboveThresholdShouldGenerateTax() {
            List<Operation> operations = Arrays.asList(
                    buy(10.00, 10000),
                    sell(20.00, 5000));

            List<TaxResult> results = taxCalculator.calculateTaxes(operations);

            assertEquals(2, results.size());
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(0).getTax()));
            assertEquals(0, new BigDecimal("10000.00").compareTo(results.get(1).getTax()));
        }

        @Test
        @DisplayName("Sell at loss should not generate tax")
        void sellAtLossShouldNotGenerateTax() {
            List<Operation> operations = Arrays.asList(
                    buy(10.00, 10000),
                    sell(5.00, 5000));

            List<TaxResult> results = taxCalculator.calculateTaxes(operations);

            assertEquals(2, results.size());
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(0).getTax()));
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(1).getTax()));
        }
    }

    @Nested
    @DisplayName("Loss Deduction Tests")
    class LossDeductionTests {

        @Test
        @DisplayName("Loss should be deducted from future profits")
        void lossShouldBeDeductedFromFutureProfits() {
            List<Operation> operations = Arrays.asList(
                    buy(10.00, 10000),
                    sell(5.00, 5000),
                    sell(20.00, 3000));

            List<TaxResult> results = taxCalculator.calculateTaxes(operations);

            assertEquals(3, results.size());
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(0).getTax()));
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(1).getTax()));
            assertEquals(0, new BigDecimal("1000.00").compareTo(results.get(2).getTax()));
        }

        @Test
        @DisplayName("Multiple profits should deduct losses progressively")
        void multipleProfitsShouldDeductLossesProgressively() {
            List<Operation> operations = Arrays.asList(
                    buy(10.00, 10000),
                    sell(2.00, 5000),
                    sell(20.00, 2000),
                    sell(20.00, 2000),
                    sell(25.00, 1000));

            List<TaxResult> results = taxCalculator.calculateTaxes(operations);

            assertEquals(5, results.size());
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(0).getTax()));
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(1).getTax()));
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(2).getTax()));
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(3).getTax()));
            assertEquals(0, new BigDecimal("3000.00").compareTo(results.get(4).getTax()));
        }
    }

    @Nested
    @DisplayName("Weighted Average Tests")
    class WeightedAverageTests {

        @Test
        @DisplayName("Weighted average should be calculated correctly for multiple buys")
        void weightedAverageShouldBeCalculatedCorrectly() {
            List<Operation> operations = Arrays.asList(
                    buy(10.00, 10000),
                    buy(25.00, 5000),
                    sell(15.00, 10000));

            List<TaxResult> results = taxCalculator.calculateTaxes(operations);

            assertEquals(3, results.size());
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(0).getTax()));
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(1).getTax()));
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(2).getTax()));
        }

        @Test
        @DisplayName("Weighted average should reset after selling all shares")
        void weightedAverageShouldResetAfterSellingAll() {
            List<Operation> operations = Arrays.asList(
                    buy(10.00, 10000),
                    sell(50.00, 10000),
                    buy(20.00, 10000),
                    sell(50.00, 10000));

            List<TaxResult> results = taxCalculator.calculateTaxes(operations);

            assertEquals(4, results.size());
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(0).getTax()));
            assertEquals(0, new BigDecimal("80000.00").compareTo(results.get(1).getTax()));
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(2).getTax()));
            assertEquals(0, new BigDecimal("60000.00").compareTo(results.get(3).getTax()));
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Sell at exactly weighted average should generate no tax")
        void sellAtWeightedAverageShouldGenerateNoTax() {
            List<Operation> operations = Arrays.asList(
                    buy(10.00, 100),
                    sell(10.00, 50));

            List<TaxResult> results = taxCalculator.calculateTaxes(operations);

            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(1).getTax()));
        }

        @Test
        @DisplayName("Sell at exactly threshold amount should not generate tax")
        void sellAtExactlyThresholdShouldNotGenerateTax() {
            List<Operation> operations = Arrays.asList(
                    buy(10.00, 10000),
                    sell(20.00, 1000));

            List<TaxResult> results = taxCalculator.calculateTaxes(operations);

            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(1).getTax()));
        }

        @Test
        @DisplayName("Loss under threshold should still be accumulated")
        void lossUnderThresholdShouldBeAccumulated() {
            List<Operation> operations = Arrays.asList(
                    buy(10.00, 10000),
                    sell(2.00, 5000),
                    sell(20.00, 2000),
                    sell(20.00, 2000),
                    sell(25.00, 1000));

            List<TaxResult> results = taxCalculator.calculateTaxes(operations);

            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(1).getTax()));
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(2).getTax()));
            assertEquals(0, BigDecimal.ZERO.compareTo(results.get(3).getTax()));
            assertEquals(0, new BigDecimal("3000.00").compareTo(results.get(4).getTax()));
        }
    }
}
