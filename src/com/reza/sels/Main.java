package com.reza.sels;

import com.reza.sels.exception.CustomerNotFoundException;
import com.reza.sels.exception.InsufficientStockException;
import com.reza.sels.exception.ProductNotFoundException;
import com.reza.sels.exception.ValidationException;
import com.reza.sels.logger.SystemLogger;
import com.reza.sels.model.customer.Customer;
import com.reza.sels.model.product.DigitalProduct;
import com.reza.sels.model.product.PhysicalProduct;
import com.reza.sels.model.product.Product;
import com.reza.sels.model.transaction.Transaction;
import com.reza.sels.service.CustomerService;
import com.reza.sels.service.ProductService;
import com.reza.sels.service.TransactionService;
import com.reza.sels.thread.ReportGeneratorThread;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Application entry point and CLI navigation.
 *
 * Responsibilities:
 * - Start the background report thread (Multithreading)
 * - Render menus and read user input
 * - Delegate every action to the Service layer
 * - Handle all exceptions gracefully (no crashes)
 *
 * Must NOT contain: SQL, business rules, or DAO calls.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final ProductService productService = new ProductService();
    private static final CustomerService customerService = new CustomerService();
    private static final TransactionService transactionService = new TransactionService();

    // ╔══════════════════════════════════════════════════════╗
    // ║ ENTRY POINT ║
    // ╚══════════════════════════════════════════════════════╝

    public static void main(String[] args) {
        startBackgroundReport();
        printBanner();

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("  → Select: ");
            switch (choice) {
                case 1 -> productMenu();
                case 2 -> customerMenu();
                case 3 -> transactionMenu();
                case 4 -> {
                    System.out.println("\n  Goodbye! Terima kasih. 👋\n");
                    running = false;
                }
                default -> System.out.println("  ❌ Invalid option. Please choose 1–4.");
            }
        }
    }

    private static void startBackgroundReport() {
        Thread reportThread = new Thread(new ReportGeneratorThread(), "ReportGeneratorThread");
        reportThread.setDaemon(true); // dies automatically when main thread exits
        reportThread.start();
    }

    private static void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║        SELS — Smart Gadget Store             ║");
        System.out.println("  ║     Console Management System  v1.0          ║");
        System.out.println("  ║  Background report prints every 10 seconds   ║");
        System.out.println("  ╚══════════════════════════════════════════════╝");
    }

    private static void printMainMenu() {
        System.out.println();
        System.out.println("  ══════════════ MAIN MENU ══════════════");
        System.out.println("    1.  Product Management");
        System.out.println("    2.  Customer Management");
        System.out.println("    3.  Transaction Management");
        System.out.println("    4.  Exit");
        System.out.println("  ════════════════════════════════════════");
    }

    // ╔══════════════════════════════════════════════════════╗
    // ║ PRODUCT MENU ║
    // ╚══════════════════════════════════════════════════════╝

    private static void productMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("  ───── Product Management ─────");
            System.out.println("    1.  View All Products");
            System.out.println("    2.  Add Physical Product");
            System.out.println("    3.  Add Digital Product");
            System.out.println("    4.  Search by ID");
            System.out.println("    5.  Search by Name");
            System.out.println("    6.  Update Product");
            System.out.println("    7.  Delete Product");
            System.out.println("    0.  ← Back");
            int choice = readInt("  → Select: ");
            switch (choice) {
                case 1 -> viewAllProducts();
                case 2 -> addPhysicalProduct();
                case 3 -> addDigitalProduct();
                case 4 -> searchProductById();
                case 5 -> searchProductByName();
                case 6 -> updateProduct();
                case 7 -> deleteProduct();
                case 0 -> back = true;
                default -> System.out.println("  ❌ Invalid option.");
            }
        }
    }

    private static void viewAllProducts() {
        try {
            ArrayList<Product> products = productService.getAllProducts();
            if (products.isEmpty()) {
                System.out.println("  (No products found)");
                return;
            }
            System.out.println("\n  ── All Products (" + products.size() + ") ──");
            for (Product p : products)
                System.out.println(p.getDisplayInfo());
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
        }
    }

    private static void addPhysicalProduct() {
        try {
            System.out.println("\n  ── Add Physical Product ──");
            String name = readString("  Name        : ");
            double price = readDouble("  Price (Rp)  : ");
            int stock = readInt("  Stock       : ");
            String category = readString("  Category    : ");
            double weight = readDouble("  Weight (kg) : ");
            int warranty = readInt("  Warranty (months): ");

            Product p = productService.createPhysicalProduct(name, price, stock, category, weight, warranty);
            System.out.println("  ✅ Added: " + p.getName() + "  [ID: " + p.getId() + "]");
        } catch (ValidationException e) {
            System.out.println("  ❌ Validation: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
            SystemLogger.log("addPhysicalProduct error: " + e.getMessage());
        }
    }

    private static void addDigitalProduct() {
        try {
            System.out.println("\n  ── Add Digital Product ──");
            String name = readString("  Name            : ");
            double price = readDouble("  Price (Rp)      : ");
            int stock = readInt("  Stock (licenses): ");
            String category = readString("  Category        : ");
            double fileSizeMB = readDouble("  File Size (MB)  : ");
            String licenseKey = readString("  License Key     : ");

            Product p = productService.createDigitalProduct(name, price, stock, category, fileSizeMB, licenseKey);
            System.out.println("  ✅ Added: " + p.getName() + "  [ID: " + p.getId() + "]");
        } catch (ValidationException e) {
            System.out.println("  ❌ Validation: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
            SystemLogger.log("addDigitalProduct error: " + e.getMessage());
        }
    }

    private static void searchProductById() {
        try {
            int id = readInt("  Product ID: ");
            Product p = productService.searchProduct(id); // overloaded — int version
            System.out.println("\n" + p.getDisplayInfo());
        } catch (ProductNotFoundException e) {
            System.out.println("  ❌ " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
        }
    }

    private static void searchProductByName() {
        try {
            String name = readString("  Name (partial): ");
            ArrayList<Product> products = productService.searchProduct(name); // overloaded — String version
            if (products.isEmpty()) {
                System.out.println("  (No products matched)");
                return;
            }
            for (Product p : products)
                System.out.println(p.getDisplayInfo());
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
        }
    }

    private static void updateProduct() {
        try {
            int id = readInt("  Product ID to update: ");
            Product product = productService.searchProduct(id);
            System.out.println("  Current → " + product.getDisplayInfo());
            System.out.println("  (Press Enter to keep current value)");

            String name = readOptional("  Name [" + product.getName() + "]: ");
            if (!name.isBlank())
                product.setName(name);

            String priceStr = readOptional("  Price [" + product.getPrice() + "]: ");
            if (!priceStr.isBlank())
                product.setPrice(Double.parseDouble(priceStr));

            String stockStr = readOptional("  Stock [" + product.getStock() + "]: ");
            if (!stockStr.isBlank())
                product.setStock(Integer.parseInt(stockStr));

            String category = readOptional("  Category [" + product.getCategory() + "]: ");
            if (!category.isBlank())
                product.setCategory(category);

            if (product instanceof PhysicalProduct pp) {
                String wStr = readOptional("  Weight kg [" + pp.getWeightKg() + "]: ");
                if (!wStr.isBlank())
                    pp.setWeightKg(Double.parseDouble(wStr));
                String wmStr = readOptional("  Warranty months [" + pp.getWarrantyMonths() + "]: ");
                if (!wmStr.isBlank())
                    pp.setWarrantyMonths(Integer.parseInt(wmStr));
            } else if (product instanceof DigitalProduct dp) {
                String fsStr = readOptional("  File Size MB [" + dp.getFileSizeMB() + "]: ");
                if (!fsStr.isBlank())
                    dp.setFileSizeMB(Double.parseDouble(fsStr));
                String lkStr = readOptional("  License Key [" + dp.getLicenseKey() + "]: ");
                if (!lkStr.isBlank())
                    dp.setLicenseKey(lkStr);
            }

            productService.updateProduct(product);
            System.out.println("  ✅ Product updated successfully.");
        } catch (ProductNotFoundException e) {
            System.out.println("  ❌ " + e.getMessage());
        } catch (ValidationException e) {
            System.out.println("  ❌ Validation: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("  ❌ Invalid number format.");
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
            SystemLogger.log("updateProduct error: " + e.getMessage());
        }
    }

    private static void deleteProduct() {
        try {
            int id = readInt("  Product ID to delete: ");
            Product p = productService.searchProduct(id);
            System.out.println("  About to delete: " + p.getName());
            System.out.print("  ⚠️  Confirm? (yes/no): ");
            String confirm = scanner.nextLine().trim();
            if ("yes".equalsIgnoreCase(confirm)) {
                productService.deleteProduct(id);
                System.out.println("  ✅ Product deleted.");
            } else {
                System.out.println("  Cancelled.");
            }
        } catch (ProductNotFoundException e) {
            System.out.println("  ❌ " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
            SystemLogger.log("deleteProduct error: " + e.getMessage());
        }
    }

    // ╔══════════════════════════════════════════════════════╗
    // ║ CUSTOMER MENU ║
    // ╚══════════════════════════════════════════════════════╝

    private static void customerMenu() {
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
                case 1 -> viewAllCustomers();
                case 2 -> registerCustomer();
                case 3 -> updateCustomer();
                case 4 -> deleteCustomer();
                case 0 -> back = true;
                default -> System.out.println("  ❌ Invalid option.");
            }
        }
    }

    private static void viewAllCustomers() {
        try {
            ArrayList<Customer> customers = customerService.getAllCustomers();
            if (customers.isEmpty()) {
                System.out.println("  (No customers found)");
                return;
            }
            System.out.println("\n  ── All Customers (" + customers.size() + ") ──");
            for (Customer c : customers)
                System.out.println("  " + c);
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
        }
    }

    private static void registerCustomer() {
        try {
            System.out.println("\n  ── Register New Customer ──");
            String name = readString("  Name  : ");
            String email = readString("  Email : ");
            String phone = readString("  Phone : ");

            Customer c = customerService.registerCustomer(name, email, phone);
            System.out.println("  ✅ Registered: " + c.getName() + "  [ID: " + c.getId() + "]");
        } catch (ValidationException e) {
            System.out.println("  ❌ Validation: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
            SystemLogger.log("registerCustomer error: " + e.getMessage());
        }
    }

    private static void updateCustomer() {
        try {
            int id = readInt("  Customer ID to update: ");
            Customer customer = customerService.findCustomer(id);
            System.out.println("  Current → " + customer);
            System.out.println("  (Press Enter to keep current value)");

            String name = readOptional("  Name [" + customer.getName() + "]: ");
            if (!name.isBlank())
                customer.setName(name);

            String email = readOptional("  Email [" + customer.getEmail() + "]: ");
            if (!email.isBlank())
                customer.setEmail(email);

            String phone = readOptional("  Phone [" + customer.getPhone() + "]: ");
            if (!phone.isBlank())
                customer.setPhone(phone);

            customerService.updateCustomer(customer);
            System.out.println("  ✅ Customer updated successfully.");
        } catch (CustomerNotFoundException e) {
            System.out.println("  ❌ " + e.getMessage());
        } catch (ValidationException e) {
            System.out.println("  ❌ Validation: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
            SystemLogger.log("updateCustomer error: " + e.getMessage());
        }
    }

    private static void deleteCustomer() {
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
            SystemLogger.log("deleteCustomer error: " + e.getMessage());
        }
    }

    // ╔══════════════════════════════════════════════════════╗
    // ║ TRANSACTION MENU ║
    // ╚══════════════════════════════════════════════════════╝

    private static void transactionMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("  ───── Transaction Management ─────");
            System.out.println("    1.  View All Transactions");
            System.out.println("    2.  Record New Sale");
            System.out.println("    0.  ← Back");
            int choice = readInt("  → Select: ");
            switch (choice) {
                case 1 -> viewAllTransactions();
                case 2 -> recordSale();
                case 0 -> back = true;
                default -> System.out.println("  ❌ Invalid option.");
            }
        }
    }

    private static void viewAllTransactions() {
        try {
            ArrayList<Transaction> transactions = transactionService.getAllTransactions();
            if (transactions.isEmpty()) {
                System.out.println("  (No transactions found)");
                return;
            }
            System.out.println("\n  ── All Transactions (" + transactions.size() + ") ──");
            for (Transaction t : transactions)
                System.out.println("  " + t);
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
        }
    }

    private static void recordSale() {
        try {
            System.out.println("\n  ── Record New Sale ──");
            System.out.println("  (Tip: use 'View All' in Customer/Product menus to find IDs)");
            int customerId = readInt("  Customer ID : ");
            int productId = readInt("  Product ID  : ");
            int quantity = readInt("  Quantity    : ");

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
            SystemLogger.log("recordSale error: " + e.getMessage());
        }
    }

    // ╔══════════════════════════════════════════════════════╗
    // ║ INPUT HELPERS ║
    // ╚══════════════════════════════════════════════════════╝

    /** Reads a non-empty string from stdin. Loops until valid input. */
    private static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty())
                return value;
            System.out.println("  ❌ Input cannot be empty.");
        }
    }

    /** Reads an integer from stdin. Loops until valid input. */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  ❌ Please enter a valid whole number.");
            }
        }
    }

    /** Reads a double from stdin. Loops until valid input. */
    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  ❌ Please enter a valid number (e.g. 1500000).");
            }
        }
    }

    /** Reads an optional value; returns empty string if user presses Enter. */
    private static String readOptional(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
