package com.shop.management.models;

import java.time.LocalDateTime;

public class Sale {
    private int transactionId;
    private LocalDateTime date;
    private double totalAmount;
    private String productsSold;

    public Sale(int transactionId, LocalDateTime date, double totalAmount, String productsSold) {
        this.transactionId = transactionId;
        this.date = date;
        this.totalAmount = totalAmount;
        this.productsSold = productsSold;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getProductsSold() {
        return productsSold;
    }

    public void setProductsSold(String productsSold) {
        this.productsSold = productsSold;
    }
}
