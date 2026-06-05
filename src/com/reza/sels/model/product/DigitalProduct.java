package com.reza.sels.model.product;

import com.reza.sels.exception.ValidationException;

/**
 * A downloadable product with no shipping cost.
 * Demonstrates: Inheritance, Polymorphism (Overriding calculateAdditionalCost)
 */
public final class DigitalProduct extends Product {

    private double fileSizeMB;
    private String licenseKey;

    public DigitalProduct(String name, double price, int stock, String category,
                          double fileSizeMB, String licenseKey) {
        super(name, price, stock, category);
        setFileSizeMB(fileSizeMB);
        this.licenseKey = licenseKey;
    }

    // ── Getters & validated setters ──────────────────────────

    public double getFileSizeMB() { return fileSizeMB; }
    public void setFileSizeMB(double fileSizeMB) {
        if (fileSizeMB < 0) throw new ValidationException("File size cannot be negative.");
        this.fileSizeMB = fileSizeMB;
    }

    public String getLicenseKey() { return licenseKey; }
    public void setLicenseKey(String licenseKey) { this.licenseKey = licenseKey; }

    /**
     * No additional cost for digital products.
     * Demonstrates: Polymorphism (Overriding)
     */
    @Override
    public double calculateAdditionalCost() {
        return 0;
    }

    @Override
    public String getDisplayInfo() {
        return String.format(
                "%s%n    [DIGITAL]  Size: %.2f MB | License: %s",
                toString(), fileSizeMB, licenseKey != null ? licenseKey : "N/A"
        );
    }
}
