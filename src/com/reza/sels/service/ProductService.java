package com.reza.sels.service;

import com.reza.sels.dao.ProductDAO;
import com.reza.sels.exception.ProductNotFoundException;
import com.reza.sels.model.product.DigitalProduct;
import com.reza.sels.model.product.PhysicalProduct;
import com.reza.sels.model.product.Product;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Business rules and validation for product operations.
 * Uses a HashMap as an in-memory search cache.
 * Demonstrates: Collection Framework (HashMap), Polymorphism (Overloading on searchProduct)
 */
public class ProductService {

    private final ProductDAO productDAO = new ProductDAO();
    private final HashMap<Integer, Product> searchCache = new HashMap<>();

    // ── Create ───────────────────────────────────────────────

    public Product createPhysicalProduct(String name, double price, int stock, String category,
                                         double weightKg, int warrantyMonths) throws SQLException {
        PhysicalProduct product = new PhysicalProduct(name, price, stock, category, weightKg, warrantyMonths);
        productDAO.addProduct(product);
        searchCache.put(product.getId(), product);
        return product;
    }

    public Product createDigitalProduct(String name, double price, int stock, String category,
                                        double fileSizeMB, String licenseKey) throws SQLException {
        DigitalProduct product = new DigitalProduct(name, price, stock, category, fileSizeMB, licenseKey);
        productDAO.addProduct(product);
        searchCache.put(product.getId(), product);
        return product;
    }

    // ── Read ─────────────────────────────────────────────────

    public ArrayList<Product> getAllProducts() throws SQLException {
        return productDAO.getAllProducts();
    }

    /**
     * Search by ID — checks cache first to avoid a DB round-trip.
     * Demonstrates: Polymorphism (Overloading)
     */
    public Product searchProduct(int id) throws SQLException {
        if (searchCache.containsKey(id)) {
            return searchCache.get(id);
        }
        Product product = productDAO.getProductById(id);
        if (product == null) {
            throw new ProductNotFoundException("Product with ID " + id + " not found.");
        }
        searchCache.put(id, product);
        return product;
    }

    /**
     * Search by partial name — always hits DB for up-to-date results.
     * Demonstrates: Polymorphism (Overloading)
     */
    public ArrayList<Product> searchProduct(String name) throws SQLException {
        return productDAO.getProductByName(name);
    }

    // ── Update ───────────────────────────────────────────────

    public void updateProduct(Product product) throws SQLException {
        productDAO.updateProduct(product);
        searchCache.put(product.getId(), product);
    }

    // ── Delete ───────────────────────────────────────────────

    public void deleteProduct(int id) throws SQLException {
        searchCache.remove(id);
        productDAO.deleteProduct(id);
    }
}
