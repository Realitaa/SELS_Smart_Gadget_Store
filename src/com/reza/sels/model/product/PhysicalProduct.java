package com.reza.sels.model.product;

import com.reza.sels.exception.ValidationException;

/**
 * A tangible product that has weight and warranty.
 * Demonstrates: Inheritance, Polymorphism (Overriding calculateAdditionalCost)
 */
public final class PhysicalProduct extends Product {

    private double weightKg;
    private int    warrantyMonths;

    public PhysicalProduct(String name, double price, int stock, String category,
                           double weightKg, int warrantyMonths) {
        super(name, price, stock, category);
        setWeightKg(weightKg);
        setWarrantyMonths(warrantyMonths);
    }

    // ── Getters & validated setters ──────────────────────────

    public double getWeightKg() { return weightKg; }
    public void setWeightKg(double weightKg) {
        if (weightKg < 0) throw new ValidationException("Weight cannot be negative.");
        this.weightKg = weightKg;
    }

    public int getWarrantyMonths() { return warrantyMonths; }
    public void setWarrantyMonths(int warrantyMonths) {
        if (warrantyMonths < 0) throw new ValidationException("Warranty months cannot be negative.");
        this.warrantyMonths = warrantyMonths;
    }

    /**
     * Shipping fee: Rp5,000 per kg.
     * Demonstrates: Polymorphism (Overriding)
     */
    @Override
    public double calculateAdditionalCost() {
        return weightKg * 5_000;
    }

    @Override
    public String getDisplayInfo() {
        return String.format(
                "%s%n    [PHYSICAL] Weight: %.2f kg | Warranty: %d mo | Shipping: Rp%,.2f",
                toString(), weightKg, warrantyMonths, calculateAdditionalCost()
        );
    }
}
