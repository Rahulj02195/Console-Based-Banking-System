package com.model;


import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.dao.BankDAO;
import com.exceptions.AccountNotFoundException;
import com.exceptions.DatabaseException;
import com.exceptions.InsufficientBalanceException;
import com.exceptions.InvalidAmountException;

public class Bank {
    private final Map<Integer, Account> accountsCache = new ConcurrentHashMap<>();
    private final BankDAO bankDAO;

    public Bank(BankDAO bankDAO) {
        this.bankDAO = bankDAO;
    }

    public int createAccount(String name, String type, BigDecimal initialAmount) throws DatabaseException {
        Account account;
        if ("SAVINGS".equalsIgnoreCase(type)) {
            account = new SavingsAccount(0, name, initialAmount, new BigDecimal("0.03"));
        } else {
            account = new CurrentAccount(0, name, initialAmount, new BigDecimal("1000.00"));
        }
        int id = bankDAO.saveAccount(account);
     
        try {
            Account created = bankDAO.getAccountById(id);
            if (created != null) {
                accountsCache.put(id, created);
            }
        } catch (DatabaseException e) {
           
        }
        return id;
    }

    public Account getAccount(int accountId) throws AccountNotFoundException, DatabaseException {
        Account a = accountsCache.get(accountId);
        if (a != null) return a;
        a = bankDAO.getAccountById(accountId);
        if (a == null) throw new AccountNotFoundException("Account " + accountId + " not found");
        accountsCache.put(accountId, a);
        return a;
    }

    public void deposit(int accountId, BigDecimal amount) throws DatabaseException, AccountNotFoundException, InvalidAmountException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new InvalidAmountException("Amount must be positive");
        Account account = getAccount(accountId);
        account.deposit(amount);
        bankDAO.updateBalance(accountId, account.getBalance());
        Transaction t = new Transaction(accountId, null, "DEPOSIT", amount);
        bankDAO.saveTransaction(t);
    }

    public void withdraw(int accountId, BigDecimal amount) throws DatabaseException, AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new InvalidAmountException("Amount must be positive");
        Account account = getAccount(accountId);
        BigDecimal newBalance = account.getBalance().subtract(amount);

    
        if (account instanceof CurrentAccount) {
            BigDecimal limit = ((CurrentAccount) account).getOverdraftLimit();
            if (newBalance.compareTo(limit.negate()) < 0) {
                throw new InsufficientBalanceException("Insufficient funds considering overdraft");
            }
        } else {
            if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
                throw new InsufficientBalanceException("Insufficient balance");
            }
        }

        account.withdraw(amount);
        bankDAO.updateBalance(accountId, account.getBalance());
        Transaction t = new Transaction(accountId, null, "WITHDRAW", amount);
        bankDAO.saveTransaction(t);
    }


    public void transfer(int fromId, int toId, BigDecimal amount) throws DatabaseException, AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new InvalidAmountException("Amount must be positive");
     
        Account from = getAccount(fromId);
        Account to = getAccount(toId);


        Object firstLock = fromId < toId ? from : to;
        Object secondLock = fromId < toId ? to : from;

        synchronized (firstLock) {
            synchronized (secondLock) {
        
                bankDAO.beginTransaction();
                try {
                  
                    BigDecimal fromNew = from.getBalance().subtract(amount);
                    if (from instanceof CurrentAccount) {
                        BigDecimal limit = ((CurrentAccount) from).getOverdraftLimit();
                        if (fromNew.compareTo(limit.negate()) < 0) {
                            throw new InsufficientBalanceException("Insufficient funds considering overdraft");
                        }
                    } else {
                        if (fromNew.compareTo(BigDecimal.ZERO) < 0) {
                            throw new InsufficientBalanceException("Insufficient funds");
                        }
                    }

                  
                    from.withdraw(amount);
                    to.deposit(amount);

                    
                    bankDAO.updateBalance(from.getAccountId(), from.getBalance());
                    bankDAO.updateBalance(to.getAccountId(), to.getBalance());

                   
                    Transaction debit = new Transaction(from.getAccountId(), to.getAccountId(), "TRANSFER_DEBIT", amount);
                    Transaction credit = new Transaction(to.getAccountId(), from.getAccountId(), "TRANSFER_CREDIT", amount);
                    bankDAO.saveTransaction(debit);
                    bankDAO.saveTransaction(credit);

                    bankDAO.commit();
                } catch (Exception e) {
                    try {
                        bankDAO.rollback();
                    } catch (DatabaseException ex) {
                  
                        ex.printStackTrace();
                    }

                    if (e instanceof InsufficientBalanceException) throw (InsufficientBalanceException)e;
                    if (e instanceof DatabaseException) throw (DatabaseException)e;
                    throw new DatabaseException("Transfer failed: " + e.getMessage(), e);
                }
            }
        }
    }

    public List<Transaction> showTransactionHistory(int accountId) throws DatabaseException {
        return bankDAO.getTransactionsByAccount(accountId);
    }

    public void showAccountDetails(int accountId) throws DatabaseException, AccountNotFoundException {
        Account a = getAccount(accountId);
        System.out.println("AccountId: " + a.getAccountId());
        System.out.println("Name: " + a.getName());
        System.out.println("Balance: " + a.getBalance());
        System.out.println("Type: " + (a instanceof SavingsAccount ? "Savings" : "Current"));
    }
}
