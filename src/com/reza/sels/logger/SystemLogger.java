package com.reza.sels.logger;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Static logger that appends timestamped error entries to system_log.txt.
 * Uses BufferedWriter in append mode so existing logs are never overwritten.
 */
public class SystemLogger {

    private static final String LOG_FILE = "system_log.txt";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private SystemLogger() {}

    /**
     * Appends a timestamped message to the log file.
     *
     * @param message description of the error or event
     */
    public static void log(String message) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOG_FILE, true))) {
            writer.write(timestamp);
            writer.newLine();
            writer.write(message);
            writer.newLine();
            writer.newLine();
        } catch (IOException e) {
            System.err.println("[LOGGER ERROR] Could not write to log file: " + e.getMessage());
        }
    }
}
