package com.reza.sels.model.product;

/**
 * Contract for any item that can be sold in SELS.
 * Demonstrates: Abstraction (Interface)
 */
public interface Sellable {

    /** Returns the additional cost beyond base price (e.g., shipping). */
    double calculateAdditionalCost();

    /** Returns a human-readable description of the product. */
    String getDisplayInfo();
}
