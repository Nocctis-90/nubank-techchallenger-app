package com.capitalgains.model;

import java.math.BigDecimal;

/**
 * Represents the tax result for a single operation.
 */
public class TaxResult {

    private BigDecimal tax;

    public TaxResult() {
    }

    public TaxResult(BigDecimal tax) {
        this.tax = tax;
    }

    public static TaxResult zero() {
        return new TaxResult(BigDecimal.ZERO);
    }

    public static TaxResult of(BigDecimal tax) {
        return new TaxResult(tax);
    }

    public BigDecimal getTax() {
        return tax;
    }

    public void setTax(BigDecimal tax) {
        this.tax = tax;
    }

    @Override
    public String toString() {
        return "TaxResult{tax=" + tax + '}';
    }
}
