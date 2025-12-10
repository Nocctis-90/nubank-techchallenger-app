package com.capitalgains.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Represents the current state of a stock portfolio.
 * Tracks quantity of shares, weighted average price, and accumulated losses.
 * This class is mutable and maintains state across operations.
 */
public class Portfolio {

    private int quantity;
    private BigDecimal weightedAveragePrice;
    private BigDecimal accumulatedLoss;

    public Portfolio() {
        this.quantity = 0;
        this.weightedAveragePrice = BigDecimal.ZERO;
        this.accumulatedLoss = BigDecimal.ZERO;
    }

    /**
     * Processes a buy operation, updating quantity and recalculating weighted
     * average price.
     * Formula: new_avg = ((current_qty * current_avg) + (buy_qty * buy_price)) /
     * (current_qty + buy_qty)
     * 
     * @param buyQuantity number of shares bought
     * @param buyPrice    price per share
     */
    public void processBuy(int buyQuantity, BigDecimal buyPrice) {
        if (quantity == 0) {
            // First purchase: weighted average equals purchase price
            weightedAveragePrice = buyPrice;
        } else {
            // Recalculate weighted average price
            BigDecimal currentTotal = weightedAveragePrice.multiply(BigDecimal.valueOf(quantity));
            BigDecimal buyTotal = buyPrice.multiply(BigDecimal.valueOf(buyQuantity));
            int newQuantity = quantity + buyQuantity;

            weightedAveragePrice = currentTotal.add(buyTotal)
                    .divide(BigDecimal.valueOf(newQuantity), 2, RoundingMode.HALF_UP);
        }
        quantity += buyQuantity;
    }

    /**
     * Processes a sell operation, updating quantity.
     * Does NOT modify weighted average price (only changes on buy).
     * 
     * @param sellQuantity number of shares sold
     */
    public void processSell(int sellQuantity) {
        quantity -= sellQuantity;

        // If all shares are sold, reset weighted average
        if (quantity == 0) {
            weightedAveragePrice = BigDecimal.ZERO;
        }
    }

    /**
     * Calculates the profit or loss for a sell operation.
     * Profit/Loss = (sell_price - weighted_avg) * quantity
     * 
     * @param sellPrice    price per share in the sell operation
     * @param sellQuantity number of shares sold
     * @return positive for profit, negative for loss
     */
    public BigDecimal calculateProfitOrLoss(BigDecimal sellPrice, int sellQuantity) {
        BigDecimal priceDifference = sellPrice.subtract(weightedAveragePrice);
        return priceDifference.multiply(BigDecimal.valueOf(sellQuantity));
    }

    /**
     * Adds a loss to the accumulated losses.
     * 
     * @param loss the loss amount (should be positive)
     */
    public void addLoss(BigDecimal loss) {
        accumulatedLoss = accumulatedLoss.add(loss);
    }

    /**
     * Deducts profit from accumulated losses and returns the remaining taxable
     * profit.
     * Updates accumulated loss after deduction.
     * 
     * @param profit the profit to deduct from accumulated losses
     * @return remaining profit after deducting losses (0 if losses exceed profit)
     */
    public BigDecimal deductLossFromProfit(BigDecimal profit) {
        if (accumulatedLoss.compareTo(profit) >= 0) {
            // Losses exceed or equal profit - deduct profit from losses, no taxable amount
            accumulatedLoss = accumulatedLoss.subtract(profit);
            return BigDecimal.ZERO;
        } else {
            // Profit exceeds losses - remaining profit is taxable
            BigDecimal taxableProfit = profit.subtract(accumulatedLoss);
            accumulatedLoss = BigDecimal.ZERO;
            return taxableProfit;
        }
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getWeightedAveragePrice() {
        return weightedAveragePrice;
    }

    public BigDecimal getAccumulatedLoss() {
        return accumulatedLoss;
    }

    @Override
    public String toString() {
        return "Portfolio{" +
                "quantity=" + quantity +
                ", weightedAveragePrice=" + weightedAveragePrice +
                ", accumulatedLoss=" + accumulatedLoss +
                '}';
    }
}
