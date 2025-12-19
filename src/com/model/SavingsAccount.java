package com.model;

import java.math.BigDecimal;

public class SavingsAccount extends Account {
    private BigDecimal interestRate; 

    public SavingsAccount(int accountId, String name, BigDecimal balance, BigDecimal interestRate) {
        super(accountId, name, balance);
        this.interestRate = interestRate;
    }

 
    public BigDecimal calculateInterest() {
        return balance.multiply(interestRate);
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }
}