package com.cryptomepay;

import com.google.gson.annotations.SerializedName;

/**
 * Order data from query response.
 */
public class OrderData {

    @SerializedName("trade_id")
    private String tradeId;

    @SerializedName("order_id")
    private String orderId;

    private double amount;

    @SerializedName("actual_amount")
    private double actualAmount;

    private String token;

    @SerializedName("chain_type")
    private String chainType;

    private int status;

    @SerializedName("block_transaction_id")
    private String blockTransactionId;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    public String getTradeId() {
        return tradeId;
    }

    public void setTradeId(String tradeId) {
        this.tradeId = tradeId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getActualAmount() {
        return actualAmount;
    }

    public void setActualAmount(double actualAmount) {
        this.actualAmount = actualAmount;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getChainType() {
        return chainType;
    }

    public void setChainType(String chainType) {
        this.chainType = chainType;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getBlockTransactionId() {
        return blockTransactionId;
    }

    public void setBlockTransactionId(String blockTransactionId) {
        this.blockTransactionId = blockTransactionId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isPending() {
        return PaymentStatus.isPending(status);
    }

    public boolean isPaid() {
        return PaymentStatus.isPaid(status);
    }

    public boolean isExpired() {
        return PaymentStatus.isExpired(status);
    }
}
