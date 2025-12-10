package com.capitalgains.model;

import com.google.gson.annotations.SerializedName;

/**
 * Enum representing the type of stock market operation.
 */
public enum OperationType {
    @SerializedName("buy")
    BUY,

    @SerializedName("sell")
    SELL
}
