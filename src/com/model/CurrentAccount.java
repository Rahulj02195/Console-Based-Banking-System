package com.model;

import java.math.BigDecimal;

public class CurrentAccount extends Account {
    private BigDecimal overdraftLimit;

    public CurrentAccount(int accountId, String name, BigDecimal balance, BigDecimal overdraftLimit) {
        super(accountId, name, balance);
        this.overdraftLimit = overdraftLimit;
    }

 
    public BigDecimal calculateInterest() {
       
        return BigDecimal.ZERO;
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

    public void setOverdraftLimit(BigDecimal overdraftLimit) {
        this.overdraftLimit = overdraftLimit;
    }
}