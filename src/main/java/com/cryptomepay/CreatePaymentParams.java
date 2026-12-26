package com.cryptomepay;

/**
 * Parameters for creating a payment.
 */
public class CreatePaymentParams {

    private String orderId;
    private double amount;
    private String currency;

    public String getCurrency() {
        return currency;
    }

    public CreatePaymentParams setCurrency(String currency) {
        this.currency = currency;
        return this;
    }
    private String notifyUrl;
    private String redirectUrl;
    private String chainType;

    public CreatePaymentParams() {
    }

    public String getOrderId() {
        return orderId;
    }

    public CreatePaymentParams setOrderId(String orderId) {
        this.orderId = orderId;
        return this;
    }

    public double getAmount() {
        return amount;
    }

    public CreatePaymentParams setAmount(double amount) {
        this.amount = amount;
        return this;
    }

    public String getNotifyUrl() {
        return notifyUrl;
    }

    public CreatePaymentParams setNotifyUrl(String notifyUrl) {
        this.notifyUrl = notifyUrl;
        return this;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }

    public CreatePaymentParams setRedirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
        return this;
    }

    public String getChainType() {
        return chainType;
    }

    public CreatePaymentParams setChainType(String chainType) {
        this.chainType = chainType;
        return this;
    }
}
