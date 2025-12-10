package com.capitalgains.model;

import com.google.gson.annotations.SerializedName;
import java.math.BigDecimal;

/**
 * Represents a stock market operation (buy or sell).
 * Uses BigDecimal for precise monetary calculations.
 */
public class Operation {

    @SerializedName("operation")
    private OperationType operationType;

    @SerializedName("unit-cost")
    private BigDecimal unitCost;

    @SerializedName("quantity")
    private int quantity;

    public Operation() {
    }

    public Operation(OperationType operationType, BigDecimal unitCost, int quantity) {
        this.operationType = operationType;
        this.unitCost = unitCost;
        this.quantity = quantity;
    }

    public OperationType getOperationType() {
        return operationType;
    }

    public void setOperationType(OperationType operationType) {
        this.operationType = operationType;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /**
     * Calculates the total value of this operation.
     * @return unit cost * quantity
     */
    public BigDecimal getTotalValue() {
        return unitCost.multiply(BigDecimal.valueOf(quantity));
    }

    public boolean isBuy() {
        return operationType == OperationType.BUY;
    }

    public boolean isSell() {
        return operationType == OperationType.SELL;
    }

    @Override
    public String toString() {
        return "Operation{" +
                "operationType=" + operationType +
                ", unitCost=" + unitCost +
                ", quantity=" + quantity +
                '}';
    }
}
