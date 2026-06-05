package com.reza.sels.model.product;

import com.reza.sels.exception.ValidationException;

/**
 * Abstract base for all sellable products.
 * Demonstrates: Abstraction (Abstract Class), Sealed Class, Encapsulation
 *
 * Sealed: only PhysicalProduct and DigitalProduct are allowed subclasses.
 */
public abstract sealed class Product implements Sellable
        permits PhysicalProduct, DigitalProduct {

    private int    id;
    private String name;
    private double price;
    private int    stock;
    private String category;

    protected Product(String name, double price, int stock, String category) {
        setName(name);
        setPrice(price);
        setStock(stock);
        this.category = category;
    }

    // ── Getters & validated setters ──────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Product name cannot be empty.");
        }
        this.name = name.trim();
    }

    public double getPrice() { return price; }
    public void setPrice(double price) {
        if (price < 0) {
            throw new ValidationException("Product price cannot be negative.");
        }
        this.price = price;
    }

    public int getStock() { return stock; }
    public void setStock(int stock) {
        if (stock < 0) {
            throw new ValidationException("Stock cannot be negative.");
        }
        this.stock = stock;
    }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    // ── Abstract methods (Polymorphism — Overriding) ──────────

    @Override
    public abstract double calculateAdditionalCost();

    @Override
    public abstract String getDisplayInfo();

    @Override
    public String toString() {
        return String.format("[ID:%d] %-30s | Rp%,.2f | Stock: %d | %s",
                id, name, price, stock, category != null ? category : "Uncategorized");
    }
}
