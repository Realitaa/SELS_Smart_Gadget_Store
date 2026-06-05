package com.reza.sels.ui;

import com.reza.sels.thread.ReportGeneratorThread;

import java.util.Scanner;

/**
 * Presentation Layer: on-demand Live Report view.
 *
 * When the user enters this view a ReportGeneratorThread is started as a
 * local daemon thread.  It prints an immediate report and then refreshes
 * every 10 seconds.  The main thread blocks on scanner.nextLine() waiting
 * for the user to press ENTER, at which point the report thread is
 * interrupted and we return to the main menu.
 *
 * This approach keeps report output confined to an explicit user action
 * rather than flooding the terminal in the background.
 *
 * Demonstrates: Multithreading (Runnable, thread lifecycle management)
 */
public class LiveReportView extends BaseMenu {

    public LiveReportView(Scanner scanner) {
        super(scanner);
    }

    public void show() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║          📊  SELS  LIVE  REPORT              ║");
        System.out.println("  ║   Refreshes every 10 seconds.                ║");
        System.out.println("  ║   Press  ENTER  to return to the main menu.  ║");
        System.out.println("  ╚══════════════════════════════════════════════╝");

        Thread reportThread = new Thread(new ReportGeneratorThread(), "LiveReportThread");
        reportThread.setDaemon(true);
        reportThread.start();

        scanner.nextLine(); // blocks until user presses Enter

        reportThread.interrupt();
        System.out.println("  Live report stopped. Returning to main menu...");
    }
}
