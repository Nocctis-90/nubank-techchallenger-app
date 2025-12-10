package com.capitalgains.service;

import com.capitalgains.model.Operation;
import com.capitalgains.model.Portfolio;
import com.capitalgains.model.TaxResult;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Service responsible for calculating capital gains tax on stock operations.
 * 
 * Tax rules:
 * - 20% tax on profit from sell operations
 * - No tax if operation total value <= R$ 20,000.00
 * - No tax on buy operations
 * - Losses can be deducted from future profits
 * - Uses weighted average price for cost basis
 */
public class TaxCalculator {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.20");
    private static final BigDecimal TAX_EXEMPTION_THRESHOLD = new BigDecimal("20000.00");

    /**
     * Processes a list of operations and calculates taxes for each.
     * Each call starts with a fresh portfolio state.
     * 
     * @param operations list of buy/sell operations
     * @return list of tax results corresponding to each operation
     */
    public List<TaxResult> calculateTaxes(List<Operation> operations) {
        List<TaxResult> results = new ArrayList<>();
        Portfolio portfolio = new Portfolio();

        for (Operation operation : operations) {
            TaxResult result = processOperation(operation, portfolio);
            results.add(result);
        }

        return results;
    }

    /**
     * Processes a single operation and returns the tax result.
     * 
     * @param operation the operation to process
     * @param portfolio the current portfolio state (will be modified)
     * @return the tax result for this operation
     */
    private TaxResult processOperation(Operation operation, Portfolio portfolio) {
        if (operation.isBuy()) {
            return processBuyOperation(operation, portfolio);
        } else {
            return processSellOperation(operation, portfolio);
        }
    }

    /**
     * Processes a buy operation.
     * Buy operations never generate tax but update the weighted average price.
     * 
     * @param operation the buy operation
     * @param portfolio the portfolio to update
     * @return always zero tax
     */
    private TaxResult processBuyOperation(Operation operation, Portfolio portfolio) {
        portfolio.processBuy(operation.getQuantity(), operation.getUnitCost());
        return TaxResult.zero();
    }

    /**
     * Processes a sell operation.
     * Calculates profit/loss and determines tax based on rules.
     * 
     * @param operation the sell operation
     * @param portfolio the portfolio to update
     * @return the calculated tax
     */
    private TaxResult processSellOperation(Operation operation, Portfolio portfolio) {
        BigDecimal totalOperationValue = operation.getTotalValue();
        BigDecimal profitOrLoss = portfolio.calculateProfitOrLoss(
                operation.getUnitCost(),
                operation.getQuantity());

        // Update portfolio quantity
        portfolio.processSell(operation.getQuantity());

        // If operation resulted in loss, accumulate it (regardless of threshold)
        if (profitOrLoss.compareTo(BigDecimal.ZERO) < 0) {
            // Store loss as positive value for easier deduction later
            portfolio.addLoss(profitOrLoss.abs());
            return TaxResult.zero();
        }

        // If operation resulted in profit
        if (profitOrLoss.compareTo(BigDecimal.ZERO) > 0) {
            // Check if total operation value exceeds exemption threshold
            // If under threshold: no tax AND no loss deduction from this profit
            if (totalOperationValue.compareTo(TAX_EXEMPTION_THRESHOLD) <= 0) {
                // Exempt from tax AND do not modify accumulated losses
                return TaxResult.zero();
            }

            // Above threshold: deduct accumulated losses from profit and calculate tax
            BigDecimal taxableProfit = portfolio.deductLossFromProfit(profitOrLoss);

            // Calculate tax on remaining taxable profit
            BigDecimal tax = taxableProfit.multiply(TAX_RATE)
                    .setScale(2, RoundingMode.HALF_UP);
            return TaxResult.of(tax);
        }

        // No profit, no loss
        return TaxResult.zero();
    }
}
