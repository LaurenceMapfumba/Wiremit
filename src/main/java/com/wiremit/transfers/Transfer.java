package com.wiremit.transfers;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transfers")
public class Transfer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerUsername;
    private Long recipientId;
    private BigDecimal amountUsd;
    private BigDecimal feeUsd;
    private BigDecimal totalUsd;
    private Instant createdAt;

    protected Transfer() {
    }

    public Transfer(
            String customerUsername,
            Long recipientId,
            BigDecimal amountUsd,
            BigDecimal feeUsd,
            BigDecimal totalUsd) {
        this.customerUsername = customerUsername;
        this.recipientId = recipientId;
        this.amountUsd = amountUsd;
        this.feeUsd = feeUsd;
        this.totalUsd = totalUsd;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getRecipientId() {
        return recipientId;
    }

    public BigDecimal getAmountUsd() {
        return amountUsd;
    }

    public BigDecimal getFeeUsd() {
        return feeUsd;
    }

    public BigDecimal getTotalUsd() {
        return totalUsd;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
