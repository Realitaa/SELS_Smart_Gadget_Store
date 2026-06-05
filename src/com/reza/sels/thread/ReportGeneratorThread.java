package com.reza.sels.thread;

import com.reza.sels.dao.CustomerDAO;
import com.reza.sels.dao.ProductDAO;
import com.reza.sels.dao.TransactionDAO;
import com.reza.sels.logger.SystemLogger;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * Background report task that runs every 10 seconds.
 * Prints a summary (products, customers, transactions, top-3 trending)
 * without blocking the main menu.
 *
 * Demonstrates: Multithreading (Runnable preferred over extending Thread)
 */
public class ReportGeneratorThread implements Runnable {

    private static final int INTERVAL_MS = 10_000;
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ProductDAO     productDAO     = new ProductDAO();
    private final CustomerDAO    customerDAO    = new CustomerDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(INTERVAL_MS);
                printReport();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void printReport() {
        try {
            int productCount     = productDAO.countProducts();
            int customerCount    = customerDAO.countCustomers();
            int transactionCount = transactionDAO.countTransactions();
            ArrayList<String> topProducts = transactionDAO.getTopProducts(3);

            String ts = LocalDateTime.now().format(FORMATTER);
            StringBuilder sb = new StringBuilder();
            sb.append("\n").append("═".repeat(56)).append("\n");
            sb.append("  📊  SELS LIVE REPORT  —  ").append(ts).append("\n");
            sb.append("═".repeat(56)).append("\n");
            sb.append(String.format("  %-16s : %d%n", "Products",     productCount));
            sb.append(String.format("  %-16s : %d%n", "Customers",    customerCount));
            sb.append(String.format("  %-16s : %d%n", "Transactions", transactionCount));
            sb.append("  Top Trending Products:\n");
            if (topProducts.isEmpty()) {
                sb.append("    (no sales recorded yet)\n");
            } else {
                for (int i = 0; i < topProducts.size(); i++) {
                    sb.append(String.format("    %d. %s%n", i + 1, topProducts.get(i)));
                }
            }
            sb.append("═".repeat(56));
            System.out.println(sb);

        } catch (SQLException e) {
            SystemLogger.log("ReportGeneratorThread error: " + e.getMessage());
        }
    }
}
