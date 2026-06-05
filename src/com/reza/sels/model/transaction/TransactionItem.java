package com.reza.sels.model.transaction;

import com.reza.sels.model.product.Product;

/**
 * One line item inside a Transaction.
 * Demonstrates: Object Relationships (Composition — holds a Product)
 */
public class TransactionItem {

    private final Product product;
    private final int     quantity;

    public TransactionItem(Product product, int quantity) {
        this.product  = product;
        this.quantity = quantity;
    }

    public Product getProduct()  { return product; }
    public int     getQuantity() { return quantity; }

    /**
     * Subtotal = (price + additional cost) × quantity.
     * Uses polymorphic calculateAdditionalCost().
     */
    public double getSubtotal() {
        return (product.getPrice() + product.calculateAdditionalCost()) * quantity;
    }

    @Override
    public String toString() {
        return String.format("  %-30s x%-3d = Rp%,.2f",
                product.getName(), quantity, getSubtotal());
    }
}
