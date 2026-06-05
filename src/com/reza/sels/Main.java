package com.reza.sels;

import com.reza.sels.ui.MainMenu;

/**
 * Application entry point.
 *
 * Responsibilities:
 *   - Bootstrap the application
 *   - Delegate all navigation to MainMenu (Presentation Layer)
 *
 * Must NOT contain: menus, SQL, business rules, or DAO calls.
 */
public class Main {

    public static void main(String[] args) {
        new MainMenu().start();
    }
}
