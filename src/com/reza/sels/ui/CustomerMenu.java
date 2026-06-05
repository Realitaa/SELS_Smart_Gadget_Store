package com.reza.sels.ui;

import com.reza.sels.exception.CustomerNotFoundException;
import com.reza.sels.exception.ValidationException;
import com.reza.sels.logger.SystemLogger;
import com.reza.sels.model.customer.Customer;
import com.reza.sels.service.CustomerService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Presentation Layer: handles all Customer-related console interactions.
 * Delegates every operation to CustomerService — contains no SQL or business rules.
 */
public class CustomerMenu extends BaseMenu {

    private final CustomerService customerService;

    public CustomerMenu(Scanner scanner, CustomerService customerService) {
        super(scanner);
        this.customerService = customerService;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("  ───── Customer Management ─────");
            System.out.println("    1.  View All Customers");
            System.out.println("    2.  Register Customer");
            System.out.println("    3.  Update Customer");
            System.out.println("    4.  Delete Customer");
            System.out.println("    0.  ← Back");
            int choice = readInt("  → Select: ");
            switch (choice) {
                case 1 -> viewAll();
                case 2 -> register();
                case 3 -> update();
                case 4 -> delete();
                case 0 -> back = true;
                default -> System.out.println("  ❌ Invalid option.");
            }
        }
    }

    // ── View ─────────────────────────────────────────────────

    private void viewAll() {
        try {
            ArrayList<Customer> customers = customerService.getAllCustomers();
            if (customers.isEmpty()) { System.out.println("  (No customers found)"); return; }
            System.out.println("\n  ── All Customers (" + customers.size() + ") ──");
            for (Customer c : customers) System.out.println("  " + c);
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
        }
    }

    // ── Register ─────────────────────────────────────────────

    private void register() {
        try {
            System.out.println("\n  ── Register New Customer ──");
            String name  = readString("  Name  : ");
            String email = readString("  Email : ");
            String phone = readString("  Phone : ");

            Customer c = customerService.registerCustomer(name, email, phone);
            System.out.println("  ✅ Registered: " + c.getName() + "  [ID: " + c.getId() + "]");
        } catch (ValidationException e) {
            System.out.println("  ❌ Validation: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
            SystemLogger.log("CustomerMenu.register error: " + e.getMessage());
        }
    }

    // ── Update ───────────────────────────────────────────────

    private void update() {
        try {
            int id = readInt("  Customer ID to update: ");
            Customer customer = customerService.findCustomer(id);
            System.out.println("  Current → " + customer);
            System.out.println("  (Press Enter to keep current value)");

            String name = readOptional("  Name [" + customer.getName() + "]: ");
            if (!name.isBlank()) customer.setName(name);

            String email = readOptional("  Email [" + customer.getEmail() + "]: ");
            if (!email.isBlank()) customer.setEmail(email);

            String phone = readOptional("  Phone [" + customer.getPhone() + "]: ");
            if (!phone.isBlank()) customer.setPhone(phone);

            customerService.updateCustomer(customer);
            System.out.println("  ✅ Customer updated successfully.");
        } catch (CustomerNotFoundException e) {
            System.out.println("  ❌ " + e.getMessage());
        } catch (ValidationException e) {
            System.out.println("  ❌ Validation: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
            SystemLogger.log("CustomerMenu.update error: " + e.getMessage());
        }
    }

    // ── Delete ───────────────────────────────────────────────

    private void delete() {
        try {
            int id = readInt("  Customer ID to delete: ");
            Customer c = customerService.findCustomer(id);
            System.out.println("  About to delete: " + c.getName());
            System.out.print("  ⚠️  Confirm? (yes/no): ");
            String confirm = scanner.nextLine().trim();
            if ("yes".equalsIgnoreCase(confirm)) {
                customerService.deleteCustomer(id);
                System.out.println("  ✅ Customer deleted.");
            } else {
                System.out.println("  Cancelled.");
            }
        } catch (CustomerNotFoundException e) {
            System.out.println("  ❌ " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
            SystemLogger.log("CustomerMenu.delete error: " + e.getMessage());
        }
    }
}
