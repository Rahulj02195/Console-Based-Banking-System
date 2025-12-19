package com.model;

import java.math.BigDecimal;

public abstract class Account {
    protected int accountId;
    protected String name;
    protected BigDecimal balance;

    public Account(int accountId, String name, BigDecimal balance) {
        this.accountId = accountId;
        this.name = name;
        this.balance = balance;
    }

    public int getAccountId() {
        return accountId;
    }

    public String getName() {
        return name;
    }

    public synchronized BigDecimal getBalance() {
        return balance;
    }

    public synchronized void deposit(BigDecimal amount) {
        balance = balance.add(amount);
    }

    public synchronized void withdraw(BigDecimal amount) {
        balance = balance.subtract(amount);
    }

    protected synchronized void setBalance(BigDecimal newBalance) {
        this.balance = newBalance;
    }

    public abstract BigDecimal calculateInterest();
}