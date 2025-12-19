package com.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
    private int transactionId;
    private int accountId;
    private Integer targetAccountId; 
    private String type; 
    private BigDecimal amount;
    private LocalDateTime timestamp;

    public Transaction(int transactionId, int accountId, Integer targetAccountId,
                       String type, BigDecimal amount, LocalDateTime timestamp) {
        this.transactionId = transactionId;
        this.accountId = accountId;
        this.targetAccountId = targetAccountId;
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
    }

    public Transaction(int accountId, Integer targetAccountId, String type, BigDecimal amount) {
        this(0, accountId, targetAccountId, type, amount, LocalDateTime.now());
    }

    public int getTransactionId() {
        return transactionId;
    }

    public int getAccountId() {
        return accountId;
    }

    public Integer getTargetAccountId() {
        return targetAccountId;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
