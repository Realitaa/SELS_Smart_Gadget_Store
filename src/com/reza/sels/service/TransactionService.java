package com.reza.sels.service;

import com.reza.sels.dao.TransactionDAO;
import com.reza.sels.exception.InsufficientStockException;
import com.reza.sels.model.customer.Customer;
import com.reza.sels.model.product.Product;
import com.reza.sels.model.transaction.Transaction;
import com.reza.sels.model.transaction.TransactionItem;

import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Business rules for recording sales.
 * Validates stock before creating a Transaction.
 */
public class TransactionService {

    private final TransactionDAO transactionDAO  = new TransactionDAO();
    private final ProductService productService  = new ProductService();
    private final CustomerService customerService = new CustomerService();

    /**
     * Records a sale: validates stock, builds the Transaction object,
     * then delegates persistence to the DAO.
     */
    public Transaction createTransaction(int customerId, int productId, int quantity)
            throws SQLException {

        Customer customer = customerService.findCustomer(customerId);
        Product  product  = productService.searchProduct(productId);

        if (product.getStock() < quantity) {
            throw new InsufficientStockException(
                    "Insufficient stock for '" + product.getName()
                    + "'. Available: " + product.getStock()
                    + ", Requested: " + quantity);
        }

        Transaction transaction = new Transaction(customer);
        transaction.addItem(new TransactionItem(product, quantity));

        transactionDAO.saveTransaction(transaction);
        return transaction;
    }

    public ArrayList<Transaction> getAllTransactions() throws SQLException {
        return transactionDAO.getAllTransactions();
    }
}
