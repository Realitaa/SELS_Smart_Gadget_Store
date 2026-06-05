package com.reza.sels.ui;

import java.util.Scanner;

/**
 * Shared base for all menu classes.
 * Centralises Scanner input helpers so sub-menus don't duplicate them.
 *
 * Demonstrates: Abstraction (Abstract Class in Presentation Layer)
 */
abstract class BaseMenu {

    protected final Scanner scanner;

    protected BaseMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    /** Reads a non-empty integer. Loops until valid. */
    protected int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  ❌ Please enter a valid whole number.");
            }
        }
    }

    /** Reads a non-negative double. Loops until valid. */
    protected double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  ❌ Please enter a valid number (e.g. 1500000).");
            }
        }
    }

    /** Reads a non-empty string. Loops until valid. */
    protected String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("  ❌ Input cannot be empty.");
        }
    }

    /** Reads an optional string — returns empty string if user pressed Enter. */
    protected String readOptional(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
