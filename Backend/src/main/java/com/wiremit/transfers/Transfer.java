package com.wiremit.transfers;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import java.math.BigDecimal;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transfers")
public class Transfer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false)
    private Recipient recipient;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amountUsd;

    @Column(name = "fee", nullable = false, precision = 12, scale = 2)
    private BigDecimal feeUsd;

    @Column(name = "total", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalUsd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TransferStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Transfer() {
    }

    public Transfer(

            Customer customer,
            Recipient recipient,
            BigDecimal amountUsd,
            BigDecimal feeUsd,
            BigDecimal totalUsd) {
        this(customer, recipient, amountUsd, feeUsd, totalUsd,
                TransferStatus.PENDING, Instant.now());
    }

    Transfer(
            Customer customer,
            Recipient recipient,
            BigDecimal amountUsd,
            BigDecimal feeUsd,
            BigDecimal totalUsd,
            TransferStatus status,
            Instant createdAt) {
        this.customer = customer;
        this.recipient = recipient;
        this.amountUsd = amountUsd;
        this.feeUsd = feeUsd;
        this.totalUsd = totalUsd;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Recipient getRecipient() {
        return recipient;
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

    public TransferStatus getStatus() {
        return status;
    }

    public void cancel() {
        if (status != TransferStatus.PENDING) {
            throw new IllegalStateException("Only pending transfers can be cancelled");
        }
        status = TransferStatus.CANCELLED;
    }
}
