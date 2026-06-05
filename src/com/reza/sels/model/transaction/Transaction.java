package com.reza.sels.model.transaction;

import com.reza.sels.model.customer.Customer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a completed sale.
 * Demonstrates: Object Relationships (Composition — Customer + List<TransactionItem>),
 *               Collection Framework (ArrayList)
 */
public class Transaction {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private int           id;
    private final Customer        customer;
    private final List<TransactionItem> items;
    private LocalDateTime transactionDate;
    private double        storedTotal; // persisted value when loaded from DB

    public Transaction(Customer customer) {
        this.customer        = customer;
        this.items           = new ArrayList<>();
        this.transactionDate = LocalDateTime.now();
        this.storedTotal     = 0;
    }

    // ── Getters / setters ────────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Customer getCustomer() { return customer; }

    public List<TransactionItem> getItems() { return items; }

    public LocalDateTime getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDateTime dt) { this.transactionDate = dt; }

    public void addItem(TransactionItem item) {
        items.add(item);
    }

    /**
     * Returns the total: calculated from items when available, otherwise
     * falls back to the value stored in the database.
     */
    public double getTotalAmount() {
        if (!items.isEmpty()) {
            return items.stream().mapToDouble(TransactionItem::getSubtotal).sum();
        }
        return storedTotal;
    }

    public void setStoredTotal(double total) { this.storedTotal = total; }

    @Override
    public String toString() {
        return String.format("Transaction #%-4d | Customer: %-20s | %s | Total: Rp%,.2f",
                id, customer.getName(), transactionDate.format(FORMATTER), getTotalAmount());
    }
}
