package com.reza.sels.ui;

import com.reza.sels.exception.CustomerNotFoundException;
import com.reza.sels.exception.InsufficientStockException;
import com.reza.sels.exception.ProductNotFoundException;
import com.reza.sels.exception.ValidationException;
import com.reza.sels.logger.SystemLogger;
import com.reza.sels.model.transaction.Transaction;
import com.reza.sels.service.TransactionService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Presentation Layer: handles all Transaction-related console interactions.
 * Delegates every operation to TransactionService — contains no SQL or business rules.
 */
public class TransactionMenu extends BaseMenu {

    private final TransactionService transactionService;

    public TransactionMenu(Scanner scanner, TransactionService transactionService) {
        super(scanner);
        this.transactionService = transactionService;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("  ───── Transaction Management ─────");
            System.out.println("    1.  View All Transactions");
            System.out.println("    2.  Record New Sale");
            System.out.println("    0.  ← Back");
            int choice = readInt("  → Select: ");
            switch (choice) {
                case 1 -> viewAll();
                case 2 -> recordSale();
                case 0 -> back = true;
                default -> System.out.println("  ❌ Invalid option.");
            }
        }
    }

    // ── View ─────────────────────────────────────────────────

    private void viewAll() {
        try {
            ArrayList<Transaction> transactions = transactionService.getAllTransactions();
            if (transactions.isEmpty()) { System.out.println("  (No transactions found)"); return; }
            System.out.println("\n  ── All Transactions (" + transactions.size() + ") ──");
            for (Transaction t : transactions) System.out.println("  " + t);
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
        }
    }

    // ── Record ───────────────────────────────────────────────

    private void recordSale() {
        try {
            System.out.println("\n  ── Record New Sale ──");
            System.out.println("  (Tip: use 'View All' in Customer/Product menus to find IDs)");
            int customerId = readInt("  Customer ID : ");
            int productId  = readInt("  Product ID  : ");
            int quantity   = readInt("  Quantity    : ");

            Transaction t = transactionService.createTransaction(customerId, productId, quantity);
            System.out.println("  ✅ Sale recorded!  Transaction ID: " + t.getId());
            System.out.printf("     Total: Rp%,.2f%n", t.getTotalAmount());
        } catch (CustomerNotFoundException | ProductNotFoundException e) {
            System.out.println("  ❌ " + e.getMessage());
        } catch (InsufficientStockException e) {
            System.out.println("  ❌ Stock error: " + e.getMessage());
        } catch (ValidationException e) {
            System.out.println("  ❌ Validation: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
            SystemLogger.log("TransactionMenu.recordSale error: " + e.getMessage());
        }
    }
}
