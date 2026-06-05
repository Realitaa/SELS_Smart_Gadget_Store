package com.reza.sels.ui;

import com.reza.sels.service.CustomerService;
import com.reza.sels.service.ProductService;
import com.reza.sels.service.TransactionService;

import java.util.Scanner;

/**
 * Presentation Layer: top-level menu.
 * Composes all sub-menus and owns the main navigation loop.
 *
 * Services are instantiated here (single instance per run) and injected
 * into sub-menus through constructor injection.
 */
public class MainMenu extends BaseMenu {

    private final ProductMenu productMenu;
    private final CustomerMenu customerMenu;
    private final TransactionMenu transactionMenu;
    private final LiveReportView liveReportView;

    public MainMenu() {
        super(new Scanner(System.in));

        ProductService productService = new ProductService();
        CustomerService customerService = new CustomerService();
        TransactionService transactionService = new TransactionService();

        this.productMenu = new ProductMenu(scanner, productService);
        this.customerMenu = new CustomerMenu(scanner, customerService);
        this.transactionMenu = new TransactionMenu(scanner, transactionService);
        this.liveReportView = new LiveReportView(scanner);
    }

    /** Bootstrap entry — called from Main. */
    public void start() {
        printBanner();

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("  → Select: ");
            switch (choice) {
                case 1 -> productMenu.show();
                case 2 -> customerMenu.show();
                case 3 -> transactionMenu.show();
                case 4 -> liveReportView.show();
                case 5 -> {
                    System.out.println("\n  Goodbye! Terima kasih. 👋\n");
                    running = false;
                }
                default -> System.out.println("  ❌ Invalid option. Please choose 1–5.");
            }
        }
    }

    private static void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║        SELS — Smart Gadget Store             ║");
        System.out.println("  ║     Console Management System  v1.1          ║");
        System.out.println("  ╚══════════════════════════════════════════════╝");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("  ══════════════ MAIN MENU ═══════════════");
        System.out.println("    1.  Product Management");
        System.out.println("    2.  Customer Management");
        System.out.println("    3.  Transaction Management");
        System.out.println("    4.  Live Report");
        System.out.println("    5.  Exit");
        System.out.println("  ═════════════════════════════════════════");
    }
}
