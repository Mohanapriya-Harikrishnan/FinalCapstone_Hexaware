package com.evcharging.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Invoice {

    private int invoiceId;
    private int sessionId;
    private BigDecimal ratePerKwh;
    private BigDecimal amount;
    private LocalDateTime issuedAt;

    public Invoice() {
    }

    public Invoice(int invoiceId, int sessionId, BigDecimal ratePerKwh, BigDecimal amount, LocalDateTime issuedAt) {
        this.invoiceId = invoiceId;
        this.sessionId = sessionId;
        this.ratePerKwh = ratePerKwh;
        this.amount = amount;
        this.issuedAt = issuedAt;
    }

    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public BigDecimal getRatePerKwh() {
        return ratePerKwh;
    }

    public void setRatePerKwh(BigDecimal ratePerKwh) {
        this.ratePerKwh = ratePerKwh;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(LocalDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }

    @Override
    public String toString() {
        return "Invoice{id=" + invoiceId + ", session=" + sessionId + ", amount=" + amount + "}";
    }
}
