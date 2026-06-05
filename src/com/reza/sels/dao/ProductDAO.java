package com.reza.sels.dao;

import com.reza.sels.database.DatabaseConnection;
import com.reza.sels.logger.SystemLogger;
import com.reza.sels.model.product.DigitalProduct;
import com.reza.sels.model.product.PhysicalProduct;
import com.reza.sels.model.product.Product;

import java.sql.*;
import java.util.ArrayList;

/**
 * CRUD operations for the products table.
 * Demonstrates: JDBC CRUD, PreparedStatement
 */
public class ProductDAO {

    private Connection getConn() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    // ── Create ───────────────────────────────────────────────

    public void addProduct(Product product) throws SQLException {
        String sql;
        if (product instanceof PhysicalProduct) {
            sql = "INSERT INTO products (name, price, stock, category, product_type, weight_kg, warranty_months) "
                + "VALUES (?, ?, ?, ?, 'PHYSICAL', ?, ?) RETURNING id";
        } else {
            sql = "INSERT INTO products (name, price, stock, category, product_type, file_size_mb, license_key) "
                + "VALUES (?, ?, ?, ?, 'DIGITAL', ?, ?) RETURNING id";
        }

        try (PreparedStatement stmt = getConn().prepareStatement(sql)) {
            stmt.setString(1, product.getName());
            stmt.setDouble(2, product.getPrice());
            stmt.setInt(3, product.getStock());
            stmt.setString(4, product.getCategory());

            if (product instanceof PhysicalProduct pp) {
                stmt.setDouble(5, pp.getWeightKg());
                stmt.setInt(6, pp.getWarrantyMonths());
            } else if (product instanceof DigitalProduct dp) {
                stmt.setDouble(5, dp.getFileSizeMB());
                stmt.setString(6, dp.getLicenseKey());
            }

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                product.setId(rs.getInt("id"));
            }
        } catch (SQLException e) {
            SystemLogger.log("ProductDAO.addProduct failed: " + e.getMessage());
            throw e;
        }
    }

    // ── Read ─────────────────────────────────────────────────

    public ArrayList<Product> getAllProducts() throws SQLException {
        ArrayList<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY id";
        try (PreparedStatement stmt = getConn().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            SystemLogger.log("ProductDAO.getAllProducts failed: " + e.getMessage());
            throw e;
        }
        return list;
    }

    /** Demonstrates: Polymorphism (Overloading) — search by int id */
    public Product getProductById(int id) throws SQLException {
        String sql = "SELECT * FROM products WHERE id = ?";
        try (PreparedStatement stmt = getConn().prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            SystemLogger.log("ProductDAO.getProductById failed: " + e.getMessage());
            throw e;
        }
        return null;
    }

    /** Demonstrates: Polymorphism (Overloading) — search by String name */
    public ArrayList<Product> getProductByName(String name) throws SQLException {
        ArrayList<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE LOWER(name) LIKE ?";
        try (PreparedStatement stmt = getConn().prepareStatement(sql)) {
            stmt.setString(1, "%" + name.toLowerCase() + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            SystemLogger.log("ProductDAO.getProductByName failed: " + e.getMessage());
            throw e;
        }
        return list;
    }

    // ── Update ───────────────────────────────────────────────

    public void updateProduct(Product product) throws SQLException {
        String sql = "UPDATE products SET name = ?, price = ?, stock = ?, category = ?, "
                   + "weight_kg = ?, warranty_months = ?, file_size_mb = ?, license_key = ? "
                   + "WHERE id = ?";
        try (PreparedStatement stmt = getConn().prepareStatement(sql)) {
            stmt.setString(1, product.getName());
            stmt.setDouble(2, product.getPrice());
            stmt.setInt(3, product.getStock());
            stmt.setString(4, product.getCategory());

            if (product instanceof PhysicalProduct pp) {
                stmt.setDouble(5, pp.getWeightKg());
                stmt.setInt(6, pp.getWarrantyMonths());
                stmt.setNull(7, Types.DECIMAL);
                stmt.setNull(8, Types.VARCHAR);
            } else if (product instanceof DigitalProduct dp) {
                stmt.setNull(5, Types.DECIMAL);
                stmt.setNull(6, Types.INTEGER);
                stmt.setDouble(7, dp.getFileSizeMB());
                stmt.setString(8, dp.getLicenseKey());
            }

            stmt.setInt(9, product.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            SystemLogger.log("ProductDAO.updateProduct failed: " + e.getMessage());
            throw e;
        }
    }

    // ── Delete ───────────────────────────────────────────────

    public void deleteProduct(int id) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ?";
        try (PreparedStatement stmt = getConn().prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            SystemLogger.log("ProductDAO.deleteProduct failed: " + e.getMessage());
            throw e;
        }
    }

    // ── Aggregate (used by ReportGeneratorThread) ─────────────

    public int countProducts() throws SQLException {
        String sql = "SELECT COUNT(*) FROM products";
        try (PreparedStatement stmt = getConn().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    // ── Row mapper ───────────────────────────────────────────

    private Product mapRow(ResultSet rs) throws SQLException {
        String type = rs.getString("product_type");
        Product product;
        if ("PHYSICAL".equals(type)) {
            product = new PhysicalProduct(
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("stock"),
                    rs.getString("category"),
                    rs.getDouble("weight_kg"),
                    rs.getInt("warranty_months")
            );
        } else {
            product = new DigitalProduct(
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("stock"),
                    rs.getString("category"),
                    rs.getDouble("file_size_mb"),
                    rs.getString("license_key")
            );
        }
        product.setId(rs.getInt("id"));
        return product;
    }
}
