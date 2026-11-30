package com.example.javafxproject.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "exchange_transactions")
public class ExchangeTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private Long transactionId;

    @Column(name = "source_amount", precision = 24, scale = 8, nullable = false)
    private BigDecimal sourceAmount;

    @Column(name = "target_amount", precision = 24, scale = 8, nullable = false)
    private BigDecimal targetAmount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_currency_code", referencedColumnName = "code", nullable = false)
    private Currency sourceCurrency;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "target_currency_code", referencedColumnName = "code", nullable = false)
    private Currency targetCurrency;

    @Column(name = "transaction_time", nullable = false)
    private LocalDateTime transactionTime;

    protected ExchangeTransaction() {
    }

    public ExchangeTransaction(BigDecimal sourceAmount, BigDecimal targetAmount,
                               Currency sourceCurrency, Currency targetCurrency) {
        this.sourceAmount = Objects.requireNonNull(sourceAmount, "sourceAmount");
        this.targetAmount = Objects.requireNonNull(targetAmount, "targetAmount");
        this.sourceCurrency = Objects.requireNonNull(sourceCurrency, "sourceCurrency");
        this.targetCurrency = Objects.requireNonNull(targetCurrency, "targetCurrency");
        if (sourceAmount.signum() < 0 || targetAmount.signum() < 0
                || sourceAmount.scale() > 8 || targetAmount.scale() > 8) {
            throw new IllegalArgumentException("Transaction amounts must be non-negative with at most 8 decimal places.");
        }
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public BigDecimal getSourceAmount() {
        return sourceAmount;
    }

    public BigDecimal getTargetAmount() {
        return targetAmount;
    }

    public Currency getSourceCurrency() {
        return sourceCurrency;
    }

    public Currency getTargetCurrency() {
        return targetCurrency;
    }

    public LocalDateTime getTransactionTime() {
        return transactionTime;
    }

    @PrePersist
    private void setTransactionTime() {
        if (transactionTime == null) {
            transactionTime = LocalDateTime.now();
        }
    }
}
