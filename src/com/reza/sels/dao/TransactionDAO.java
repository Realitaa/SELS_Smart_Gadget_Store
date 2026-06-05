package com.reza.sels.dao;

import com.reza.sels.database.DatabaseConnection;
import com.reza.sels.logger.SystemLogger;
import com.reza.sels.model.customer.Customer;
import com.reza.sels.model.transaction.Transaction;
import com.reza.sels.model.transaction.TransactionItem;

import java.sql.*;
import java.util.ArrayList;

/**
 * CRUD operations for transactions and transaction_items.
 * Uses a DB transaction (commit/rollback) for atomicity.
 * Demonstrates: JDBC CRUD, PreparedStatement, executeBatch
 */
public class TransactionDAO {

    private final CustomerDAO customerDAO = new CustomerDAO();

    private Connection getConn() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    // ── Create ───────────────────────────────────────────────

    /**
     * Atomically saves transaction header, line items, and decrements stock.
     * Rolls back everything if any step fails.
     */
    public void saveTransaction(Transaction transaction) throws SQLException {
        Connection conn = getConn();
        conn.setAutoCommit(false);
        try {
            // 1. Insert transaction header
            int txId;
            String txSql = "INSERT INTO transactions (customer_id, transaction_date, total_amount) "
                         + "VALUES (?, ?, ?) RETURNING id";
            try (PreparedStatement stmt = conn.prepareStatement(txSql)) {
                stmt.setInt(1, transaction.getCustomer().getId());
                stmt.setTimestamp(2, Timestamp.valueOf(transaction.getTransactionDate()));
                stmt.setDouble(3, transaction.getTotalAmount());
                ResultSet rs = stmt.executeQuery();
                rs.next();
                txId = rs.getInt("id");
                transaction.setId(txId);
            }

            // 2. Insert line items (batch)
            String itemSql = "INSERT INTO transaction_items (transaction_id, product_id, quantity, subtotal) "
                           + "VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(itemSql)) {
                for (TransactionItem item : transaction.getItems()) {
                    stmt.setInt(1, txId);
                    stmt.setInt(2, item.getProduct().getId());
                    stmt.setInt(3, item.getQuantity());
                    stmt.setDouble(4, item.getSubtotal());
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }

            // 3. Decrement stock (batch)
            String stockSql = "UPDATE products SET stock = stock - ? WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(stockSql)) {
                for (TransactionItem item : transaction.getItems()) {
                    stmt.setInt(1, item.getQuantity());
                    stmt.setInt(2, item.getProduct().getId());
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }

            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            SystemLogger.log("TransactionDAO.saveTransaction rolled back: " + e.getMessage());
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    // ── Read ─────────────────────────────────────────────────

    public ArrayList<Transaction> getAllTransactions() throws SQLException {
        ArrayList<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY id DESC";
        try (PreparedStatement stmt = getConn().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Customer customer = customerDAO.getCustomerById(rs.getInt("customer_id"));
                if (customer == null) continue;

                Transaction tx = new Transaction(customer);
                tx.setId(rs.getInt("id"));
                tx.setTransactionDate(rs.getTimestamp("transaction_date").toLocalDateTime());
                tx.setStoredTotal(rs.getDouble("total_amount"));
                list.add(tx);
            }
        } catch (SQLException e) {
            SystemLogger.log("TransactionDAO.getAllTransactions failed: " + e.getMessage());
            throw e;
        }
        return list;
    }

    // ── Aggregates (used by ReportGeneratorThread) ────────────

    public int countTransactions() throws SQLException {
        String sql = "SELECT COUNT(*) FROM transactions";
        try (PreparedStatement stmt = getConn().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    public ArrayList<String> getTopProducts(int limit) throws SQLException {
        ArrayList<String> result = new ArrayList<>();
        String sql = "SELECT p.name, SUM(ti.quantity) AS total_sold "
                   + "FROM transaction_items ti "
                   + "JOIN products p ON ti.product_id = p.id "
                   + "GROUP BY p.name "
                   + "ORDER BY total_sold DESC "
                   + "LIMIT ?";
        try (PreparedStatement stmt = getConn().prepareStatement(sql)) {
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                result.add(rs.getString("name") + " (sold: " + rs.getInt("total_sold") + " units)");
            }
        } catch (SQLException e) {
            SystemLogger.log("TransactionDAO.getTopProducts failed: " + e.getMessage());
            throw e;
        }
        return result;
    }
}
