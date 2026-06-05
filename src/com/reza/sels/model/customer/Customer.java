package com.reza.sels.model.customer;

import com.reza.sels.exception.ValidationException;

/**
 * Represents a registered customer of the store.
 * Demonstrates: Encapsulation (private fields + validated setters), Class & Object
 */
public class Customer {

    private int    id;
    private String name;
    private String email;
    private String phone;

    public Customer(String name, String email, String phone) {
        setName(name);
        setEmail(email);
        this.phone = phone;
    }

    // ── Getters & validated setters ──────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Customer name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (email == null || !email.contains("@") || !email.contains(".")) {
            throw new ValidationException("Invalid email address: " + email);
        }
        this.email = email.trim().toLowerCase();
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() {
        return String.format("[ID:%d] %-25s | %s | %s",
                id, name, email, phone != null ? phone : "N/A");
    }
}
