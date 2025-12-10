package com.capitalgains.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Portfolio class.
 */
class PortfolioTest {

    @Test
    @DisplayName("New portfolio should have zero values")
    void newPortfolioShouldHaveZeroValues() {
        Portfolio portfolio = new Portfolio();

        assertEquals(0, portfolio.getQuantity());
        assertEquals(0, BigDecimal.ZERO.compareTo(portfolio.getWeightedAveragePrice()));
        assertEquals(0, BigDecimal.ZERO.compareTo(portfolio.getAccumulatedLoss()));
    }

    @Test
    @DisplayName("First buy should set weighted average price to buy price")
    void firstBuyShouldSetWeightedAveragePrice() {
        Portfolio portfolio = new Portfolio();

        portfolio.processBuy(100, new BigDecimal("10.00"));

        assertEquals(100, portfolio.getQuantity());
        assertEquals(0, new BigDecimal("10.00").compareTo(portfolio.getWeightedAveragePrice()));
    }

    @Test
    @DisplayName("Multiple buys should calculate correct weighted average")
    void multipleBuysShouldCalculateWeightedAverage() {
        Portfolio portfolio = new Portfolio();

        // Buy 10 shares at $20
        portfolio.processBuy(10, new BigDecimal("20.00"));
        // Sell 5 shares (quantity = 5)
        portfolio.processSell(5);
        // Buy 5 shares at $10
        portfolio.processBuy(5, new BigDecimal("10.00"));

        // Expected: ((5 * 20) + (5 * 10)) / 10 = 15.00
        assertEquals(10, portfolio.getQuantity());
        assertEquals(0, new BigDecimal("15.00").compareTo(portfolio.getWeightedAveragePrice()));
    }

    @Test
    @DisplayName("Weighted average should be calculated correctly for Case #4")
    void weightedAverageCase4() {
        Portfolio portfolio = new Portfolio();

        // Buy 10000 shares at $10
        portfolio.processBuy(10000, new BigDecimal("10.00"));
        // Buy 5000 shares at $25
        portfolio.processBuy(5000, new BigDecimal("25.00"));

        // Expected: ((10000 * 10) + (5000 * 25)) / 15000 = 15.00
        assertEquals(15000, portfolio.getQuantity());
        assertEquals(0, new BigDecimal("15.00").compareTo(portfolio.getWeightedAveragePrice()));
    }

    @Test
    @DisplayName("Sell should decrease quantity but not change weighted average")
    void sellShouldDecreaseQuantity() {
        Portfolio portfolio = new Portfolio();
        portfolio.processBuy(100, new BigDecimal("10.00"));

        portfolio.processSell(50);

        assertEquals(50, portfolio.getQuantity());
        assertEquals(0, new BigDecimal("10.00").compareTo(portfolio.getWeightedAveragePrice()));
    }

    @Test
    @DisplayName("Selling all shares should reset weighted average to zero")
    void sellingAllSharesShouldResetWeightedAverage() {
        Portfolio portfolio = new Portfolio();
        portfolio.processBuy(100, new BigDecimal("10.00"));

        portfolio.processSell(100);

        assertEquals(0, portfolio.getQuantity());
        assertEquals(0, BigDecimal.ZERO.compareTo(portfolio.getWeightedAveragePrice()));
    }

    @Test
    @DisplayName("Calculate profit correctly when selling above weighted average")
    void calculateProfitWhenSellingAboveAverage() {
        Portfolio portfolio = new Portfolio();
        portfolio.processBuy(100, new BigDecimal("10.00"));

        BigDecimal profitOrLoss = portfolio.calculateProfitOrLoss(
                new BigDecimal("15.00"), 50);

        // (15 - 10) * 50 = 250
        assertEquals(0, new BigDecimal("250.00").compareTo(profitOrLoss));
    }

    @Test
    @DisplayName("Calculate loss correctly when selling below weighted average")
    void calculateLossWhenSellingBelowAverage() {
        Portfolio portfolio = new Portfolio();
        portfolio.processBuy(100, new BigDecimal("10.00"));

        BigDecimal profitOrLoss = portfolio.calculateProfitOrLoss(
                new BigDecimal("5.00"), 50);

        // (5 - 10) * 50 = -250
        assertEquals(0, new BigDecimal("-250.00").compareTo(profitOrLoss));
    }

    @Test
    @DisplayName("Accumulated loss should be tracked correctly")
    void accumulatedLossShouldBeTracked() {
        Portfolio portfolio = new Portfolio();

        portfolio.addLoss(new BigDecimal("100.00"));
        portfolio.addLoss(new BigDecimal("50.00"));

        assertEquals(0, new BigDecimal("150.00").compareTo(portfolio.getAccumulatedLoss()));
    }

    @Test
    @DisplayName("Deduct loss from profit when loss exceeds profit")
    void deductLossFromProfitWhenLossExceedsProfit() {
        Portfolio portfolio = new Portfolio();
        portfolio.addLoss(new BigDecimal("100.00"));

        BigDecimal taxableProfit = portfolio.deductLossFromProfit(new BigDecimal("30.00"));

        assertEquals(0, BigDecimal.ZERO.compareTo(taxableProfit));
        assertEquals(0, new BigDecimal("70.00").compareTo(portfolio.getAccumulatedLoss()));
    }

    @Test
    @DisplayName("Deduct loss from profit when profit exceeds loss")
    void deductLossFromProfitWhenProfitExceedsLoss() {
        Portfolio portfolio = new Portfolio();
        portfolio.addLoss(new BigDecimal("50.00"));

        BigDecimal taxableProfit = portfolio.deductLossFromProfit(new BigDecimal("100.00"));

        assertEquals(0, new BigDecimal("50.00").compareTo(taxableProfit));
        assertEquals(0, BigDecimal.ZERO.compareTo(portfolio.getAccumulatedLoss()));
    }

    @Test
    @DisplayName("Deduct loss from profit when amounts are equal")
    void deductLossFromProfitWhenEqual() {
        Portfolio portfolio = new Portfolio();
        portfolio.addLoss(new BigDecimal("100.00"));

        BigDecimal taxableProfit = portfolio.deductLossFromProfit(new BigDecimal("100.00"));

        assertEquals(0, BigDecimal.ZERO.compareTo(taxableProfit));
        assertEquals(0, BigDecimal.ZERO.compareTo(portfolio.getAccumulatedLoss()));
    }
}
