package com.reza.sels.ui;

import com.reza.sels.exception.ProductNotFoundException;
import com.reza.sels.exception.ValidationException;
import com.reza.sels.logger.SystemLogger;
import com.reza.sels.model.product.DigitalProduct;
import com.reza.sels.model.product.PhysicalProduct;
import com.reza.sels.model.product.Product;
import com.reza.sels.service.ProductService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Presentation Layer: handles all Product-related console interactions.
 * Delegates every operation to ProductService — contains no SQL or business rules.
 */
public class ProductMenu extends BaseMenu {

    private final ProductService productService;

    public ProductMenu(Scanner scanner, ProductService productService) {
        super(scanner);
        this.productService = productService;
    }

    public void show() {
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
                case 1 -> viewAll();
                case 2 -> addPhysical();
                case 3 -> addDigital();
                case 4 -> searchById();
                case 5 -> searchByName();
                case 6 -> update();
                case 7 -> delete();
                case 0 -> back = true;
                default -> System.out.println("  ❌ Invalid option.");
            }
        }
    }

    // ── View ─────────────────────────────────────────────────

    private void viewAll() {
        try {
            ArrayList<Product> products = productService.getAllProducts();
            if (products.isEmpty()) { System.out.println("  (No products found)"); return; }
            System.out.println("\n  ── All Products (" + products.size() + ") ──");
            for (Product p : products) System.out.println(p.getDisplayInfo());
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
        }
    }

    // ── Add ──────────────────────────────────────────────────

    private void addPhysical() {
        try {
            System.out.println("\n  ── Add Physical Product ──");
            String name     = readString("  Name             : ");
            double price    = readDouble("  Price (Rp)       : ");
            int    stock    = readInt(   "  Stock            : ");
            String category = readString("  Category         : ");
            double weight   = readDouble("  Weight (kg)      : ");
            int    warranty = readInt(   "  Warranty (months): ");

            Product p = productService.createPhysicalProduct(name, price, stock, category, weight, warranty);
            System.out.println("  ✅ Added: " + p.getName() + "  [ID: " + p.getId() + "]");
        } catch (ValidationException e) {
            System.out.println("  ❌ Validation: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
            SystemLogger.log("ProductMenu.addPhysical error: " + e.getMessage());
        }
    }

    private void addDigital() {
        try {
            System.out.println("\n  ── Add Digital Product ──");
            String name       = readString("  Name             : ");
            double price      = readDouble("  Price (Rp)       : ");
            int    stock      = readInt(   "  Stock (licenses) : ");
            String category   = readString("  Category         : ");
            double fileSizeMB = readDouble("  File Size (MB)   : ");
            String licenseKey = readString("  License Key      : ");

            Product p = productService.createDigitalProduct(name, price, stock, category, fileSizeMB, licenseKey);
            System.out.println("  ✅ Added: " + p.getName() + "  [ID: " + p.getId() + "]");
        } catch (ValidationException e) {
            System.out.println("  ❌ Validation: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
            SystemLogger.log("ProductMenu.addDigital error: " + e.getMessage());
        }
    }

    // ── Search ───────────────────────────────────────────────

    private void searchById() {
        try {
            int id = readInt("  Product ID: ");
            Product p = productService.searchProduct(id);
            System.out.println("\n" + p.getDisplayInfo());
        } catch (ProductNotFoundException e) {
            System.out.println("  ❌ " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
        }
    }

    private void searchByName() {
        try {
            String name = readString("  Name (partial): ");
            ArrayList<Product> products = productService.searchProduct(name);
            if (products.isEmpty()) { System.out.println("  (No products matched)"); return; }
            for (Product p : products) System.out.println(p.getDisplayInfo());
        } catch (SQLException e) {
            System.out.println("  ❌ Database error: " + e.getMessage());
        }
    }

    // ── Update ───────────────────────────────────────────────

    private void update() {
        try {
            int id = readInt("  Product ID to update: ");
            Product product = productService.searchProduct(id);
            System.out.println("  Current → " + product.getDisplayInfo());
            System.out.println("  (Press Enter to keep current value)");

            String name = readOptional("  Name [" + product.getName() + "]: ");
            if (!name.isBlank()) product.setName(name);

            String priceStr = readOptional("  Price [" + product.getPrice() + "]: ");
            if (!priceStr.isBlank()) product.setPrice(Double.parseDouble(priceStr));

            String stockStr = readOptional("  Stock [" + product.getStock() + "]: ");
            if (!stockStr.isBlank()) product.setStock(Integer.parseInt(stockStr));

            String category = readOptional("  Category [" + product.getCategory() + "]: ");
            if (!category.isBlank()) product.setCategory(category);

            if (product instanceof PhysicalProduct pp) {
                String wStr = readOptional("  Weight kg [" + pp.getWeightKg() + "]: ");
                if (!wStr.isBlank()) pp.setWeightKg(Double.parseDouble(wStr));
                String wmStr = readOptional("  Warranty months [" + pp.getWarrantyMonths() + "]: ");
                if (!wmStr.isBlank()) pp.setWarrantyMonths(Integer.parseInt(wmStr));
            } else if (product instanceof DigitalProduct dp) {
                String fsStr = readOptional("  File Size MB [" + dp.getFileSizeMB() + "]: ");
                if (!fsStr.isBlank()) dp.setFileSizeMB(Double.parseDouble(fsStr));
                String lkStr = readOptional("  License Key [" + dp.getLicenseKey() + "]: ");
                if (!lkStr.isBlank()) dp.setLicenseKey(lkStr);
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
            SystemLogger.log("ProductMenu.update error: " + e.getMessage());
        }
    }

    // ── Delete ───────────────────────────────────────────────

    private void delete() {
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
            SystemLogger.log("ProductMenu.delete error: " + e.getMessage());
        }
    }
}
