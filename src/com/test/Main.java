package com.test;


import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

import com.dao.BankDAO;
import com.exceptions.AccountNotFoundException;
import com.exceptions.DatabaseException;
import com.exceptions.InsufficientBalanceException;
import com.exceptions.InvalidAmountException;
import com.model.Bank;
import com.model.Transaction;

public class Main {
    public static void main(String[] args) {
        try {
            BankDAO dao = new BankDAO();
            Bank bank = new Bank(dao);
            Scanner sc = new Scanner(System.in);

            System.out.println("Simple Bank Backend (Console)");
            while (true) {
                System.out.println("\nChoose:");
                System.out.println("1. Create account (SAVINGS/CURRENT)");
                System.out.println("2. Deposit");
                System.out.println("3. Withdraw");
                System.out.println("4. Transfer");
                System.out.println("5. Show Account Details");
                System.out.println("6. Show Transaction History");
                System.out.println("7. Multithread demo (2 threads operate same account)");
                System.out.println("0. Exit");
                System.out.print("> ");

                int choice = Integer.parseInt(sc.nextLine().trim());
                try {
                    if (choice == 0) break;
                    switch (choice) {
                        case 1:
                            System.out.print("Name: ");
                            String name = sc.nextLine().trim();
                            System.out.print("Type (SAVINGS/CURRENT): ");
                            String type = sc.nextLine().trim();
                            System.out.print("Initial amount: ");
                            BigDecimal init = new BigDecimal(sc.nextLine().trim());
                            int id = bank.createAccount(name, type, init);
                            System.out.println("Account created with id: " + id);
                            break;
                        case 2:
                            System.out.print("Account id: ");
                            int accIdD = Integer.parseInt(sc.nextLine().trim());
                            System.out.print("Amount: ");
                            BigDecimal amtD = new BigDecimal(sc.nextLine().trim());
                            bank.deposit(accIdD, amtD);
                            System.out.println("Deposit successful");
                            break;
                        case 3:
                            System.out.print("Account id: ");
                            int accIdW = Integer.parseInt(sc.nextLine().trim());
                            System.out.print("Amount: ");
                            BigDecimal amtW = new BigDecimal(sc.nextLine().trim());
                            bank.withdraw(accIdW, amtW);
                            System.out.println("Withdraw successful");
                            break;
                        case 4:
                            System.out.print("From id: ");
                            int from = Integer.parseInt(sc.nextLine().trim());
                            System.out.print("To id: ");
                            int to = Integer.parseInt(sc.nextLine().trim());
                            System.out.print("Amount: ");
                            BigDecimal amtT = new BigDecimal(sc.nextLine().trim());
                            bank.transfer(from, to, amtT);
                            System.out.println("Transfer successful");
                            break;
                        case 5:
                            System.out.print("Account id: ");
                            int acc = Integer.parseInt(sc.nextLine().trim());
                            bank.showAccountDetails(acc);
                            break;
                        case 6:
                            System.out.print("Account id: ");
                            int acct = Integer.parseInt(sc.nextLine().trim());
                            List<Transaction> txs = bank.showTransactionHistory(acct);
                            System.out.println("Transactions:");
                            for (Transaction t : txs) {
                                System.out.printf("%s | %s | amount=%s | target=%s%n",
                                        t.getTimestamp(), t.getType(), t.getAmount(), t.getTargetAccountId());
                            }
                            break;
                        case 7:
                            System.out.print("Account id to test concurrency on: ");
                            int testId = Integer.parseInt(sc.nextLine().trim());
                            System.out.println("Starting two threads: deposit 500 and withdraw 300 concurrently");
                            Thread t1 = new Thread(() -> {
                                try {
                                    bank.deposit(testId, new BigDecimal("500"));
                                    System.out.println("[T1] deposit done");
                                } catch (Exception e) {
                                    System.out.println("[T1] error: " + e.getMessage());
                                }
                            });
                            Thread t2 = new Thread(() -> {
                                try {
                                    bank.withdraw(testId, new BigDecimal("300"));
                                    System.out.println("[T2] withdraw done");
                                } catch (Exception e) {
                                    System.out.println("[T2] error: " + e.getMessage());
                                }
                            });
                            t1.start();
                            t2.start();
                            t1.join();
                            t2.join();
                            System.out.println("Final balance:");
                            bank.showAccountDetails(testId);
                            break;
                        default:
                            System.out.println("Invalid option");
                    }
                } catch (AccountNotFoundException | InvalidAmountException | InsufficientBalanceException | DatabaseException ex) {
                    System.out.println("Operation failed: " + ex.getMessage());
                } catch (Exception ex) {
                    System.out.println("Unexpected error: " + ex.getMessage());
                    ex.printStackTrace();
                }
            }

            sc.close();
            System.out.println("Goodbye.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to start application: " + e.getMessage());
        }
    }
}
