package com.dao;



import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.exceptions.DatabaseException;
import com.model.Account;
import com.model.CurrentAccount;
import com.model.SavingsAccount;
import com.model.Transaction;

public class BankDAO {
    private final String url = "jdbc:mysql://localhost:3306/bank";
    private final String user = "root";
    private final String pass = "root";

    private Connection connection;

    public BankDAO() throws DatabaseException {
        try {
            connection = DriverManager.getConnection(url, user, pass);
            initDatabase();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to connect to DB", e);
        }
    }

    private void initDatabase() throws SQLException {
      
        String createAccounts = "CREATE TABLE IF NOT EXISTS accounts (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(200), " +
                "type VARCHAR(50), " +
                "balance DECIMAL(19,4), " +
                "interest_rate DECIMAL(10,6), " +
                "overdraft_limit DECIMAL(19,4)" +
                ")";
        String createTransactions = "CREATE TABLE IF NOT EXISTS transactions (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "account_id INT, " +
                "target_account_id INT, " +
                "type VARCHAR(50), " +
                "amount DECIMAL(19,4), " +
                "timestamp TIMESTAMP" +
                ")";

        try (Statement st = connection.createStatement()) {
            st.execute(createAccounts);
            st.execute(createTransactions);
        }
    }

   
    public void beginTransaction() throws DatabaseException {
        try {
            connection.setAutoCommit(false);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to begin transaction", e);
        }
    }

    public void commit() throws DatabaseException {
        try {
            connection.commit();
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to commit transaction", e);
        }
    }

    public void rollback() throws DatabaseException {
        try {
            connection.rollback();
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to rollback transaction", e);
        }
    }

   
    public int saveAccount(Account account) throws DatabaseException {
        String sql = "INSERT INTO accounts (name, type, balance, interest_rate, overdraft_limit) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, account.getName());
            if (account instanceof SavingsAccount) {
                ps.setString(2, "SAVINGS");
                ps.setBigDecimal(3, account.getBalance());
                ps.setBigDecimal(4, ((SavingsAccount) account).getInterestRate());
                ps.setNull(5, Types.DECIMAL);
            } else if (account instanceof CurrentAccount) {
                ps.setString(2, "CURRENT");
                ps.setBigDecimal(3, account.getBalance());
                ps.setNull(4, Types.DECIMAL);
                ps.setBigDecimal(5, ((CurrentAccount) account).getOverdraftLimit());
            } else {
                ps.setString(2, "UNKNOWN");
                ps.setBigDecimal(3, account.getBalance());
                ps.setNull(4, Types.DECIMAL);
                ps.setNull(5, Types.DECIMAL);
            }
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            throw new DatabaseException("Failed to obtain generated account id", null);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save account", e);
        }
    }

    public Account getAccountById(int accountId) throws DatabaseException {
        String sql = "SELECT id, name, type, balance, interest_rate, overdraft_limit FROM accounts WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String type = rs.getString("type");
                    String name = rs.getString("name");
                    BigDecimal balance = rs.getBigDecimal("balance");
                    if ("SAVINGS".equalsIgnoreCase(type)) {
                        BigDecimal rate = rs.getBigDecimal("interest_rate");
                        return new SavingsAccount(accountId, name, balance, rate != null ? rate : BigDecimal.ZERO);
                    } else if ("CURRENT".equalsIgnoreCase(type)) {
                        BigDecimal od = rs.getBigDecimal("overdraft_limit");
                        return new CurrentAccount(accountId, name, balance, od != null ? od : BigDecimal.ZERO);
                    } else {
                     
                        return new SavingsAccount(accountId, name, balance, BigDecimal.ZERO);
                    }
                } else {
                    return null;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch account", e);
        }
    }

    public void updateBalance(int accountId, BigDecimal newBalance) throws DatabaseException {
        String sql = "UPDATE accounts SET balance = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setBigDecimal(1, newBalance);
            ps.setInt(2, accountId);
            int updated = ps.executeUpdate();
            if (updated != 1) {
                throw new DatabaseException("Update affected " + updated + " rows for account " + accountId, null);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update balance", e);
        }
    }

    public void saveTransaction(Transaction t) throws DatabaseException {
        String sql = "INSERT INTO transactions (account_id, target_account_id, type, amount, timestamp) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, t.getAccountId());
            if (t.getTargetAccountId() == null) ps.setNull(2, Types.INTEGER);
            else ps.setInt(2, t.getTargetAccountId());
            ps.setString(3, t.getType());
            ps.setBigDecimal(4, t.getAmount());
            ps.setTimestamp(5, Timestamp.valueOf(t.getTimestamp()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save transaction", e);
        }
    }

    public List<Transaction> getTransactionsByAccount(int accountId) throws DatabaseException {
        String sql = "SELECT id, account_id, target_account_id, type, amount, timestamp FROM transactions WHERE account_id = ? ORDER BY timestamp DESC";
        List<Transaction> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int tid = rs.getInt("id");
                    int aid = rs.getInt("account_id");
                    int target = rs.getInt("target_account_id");
                    if (rs.wasNull()) {
                    
                        Transaction t = new Transaction(tid, aid, null, rs.getString("type"), rs.getBigDecimal("amount"), rs.getTimestamp("timestamp").toLocalDateTime());
                        list.add(t);
                    } else {
                        Transaction t = new Transaction(tid, aid, target, rs.getString("type"), rs.getBigDecimal("amount"), rs.getTimestamp("timestamp").toLocalDateTime());
                        list.add(t);
                    }
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch transactions", e);
        }
    }

 
}
