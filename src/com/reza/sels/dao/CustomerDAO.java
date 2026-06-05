package com.reza.sels.dao;

import com.reza.sels.database.DatabaseConnection;
import com.reza.sels.logger.SystemLogger;
import com.reza.sels.model.customer.Customer;

import java.sql.*;
import java.util.ArrayList;

/**
 * CRUD operations for the customers table.
 * Demonstrates: JDBC CRUD, PreparedStatement
 */
public class CustomerDAO {

    private Connection getConn() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    // ── Create ───────────────────────────────────────────────

    public void addCustomer(Customer customer) throws SQLException {
        String sql = "INSERT INTO customers (name, email, phone) VALUES (?, ?, ?) RETURNING id";
        try (PreparedStatement stmt = getConn().prepareStatement(sql)) {
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getEmail());
            stmt.setString(3, customer.getPhone());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) customer.setId(rs.getInt("id"));
        } catch (SQLException e) {
            SystemLogger.log("CustomerDAO.addCustomer failed: " + e.getMessage());
            throw e;
        }
    }

    // ── Read ─────────────────────────────────────────────────

    public ArrayList<Customer> getAllCustomers() throws SQLException {
        ArrayList<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM customers ORDER BY id";
        try (PreparedStatement stmt = getConn().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            SystemLogger.log("CustomerDAO.getAllCustomers failed: " + e.getMessage());
            throw e;
        }
        return list;
    }

    public Customer getCustomerById(int id) throws SQLException {
        String sql = "SELECT * FROM customers WHERE id = ?";
        try (PreparedStatement stmt = getConn().prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            SystemLogger.log("CustomerDAO.getCustomerById failed: " + e.getMessage());
            throw e;
        }
        return null;
    }

    // ── Update ───────────────────────────────────────────────

    public void updateCustomer(Customer customer) throws SQLException {
        String sql = "UPDATE customers SET name = ?, email = ?, phone = ? WHERE id = ?";
        try (PreparedStatement stmt = getConn().prepareStatement(sql)) {
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getEmail());
            stmt.setString(3, customer.getPhone());
            stmt.setInt(4, customer.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            SystemLogger.log("CustomerDAO.updateCustomer failed: " + e.getMessage());
            throw e;
        }
    }

    // ── Delete ───────────────────────────────────────────────

    public void deleteCustomer(int id) throws SQLException {
        String sql = "DELETE FROM customers WHERE id = ?";
        try (PreparedStatement stmt = getConn().prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            SystemLogger.log("CustomerDAO.deleteCustomer failed: " + e.getMessage());
            throw e;
        }
    }

    // ── Aggregate ────────────────────────────────────────────

    public int countCustomers() throws SQLException {
        String sql = "SELECT COUNT(*) FROM customers";
        try (PreparedStatement stmt = getConn().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    // ── Row mapper ───────────────────────────────────────────

    private Customer mapRow(ResultSet rs) throws SQLException {
        Customer c = new Customer(
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone")
        );
        c.setId(rs.getInt("id"));
        return c;
    }
}
