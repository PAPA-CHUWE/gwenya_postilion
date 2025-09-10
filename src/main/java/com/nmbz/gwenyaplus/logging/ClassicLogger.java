package com.nmbz.gwenyaplus.logging;

import org.springframework.stereotype.Component;

@Component
public class ClassicLogger {

    // ANSI color codes with bold styling
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String BLUE = "\u001B[34m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED = "\u001B[31m";
    private static final String CYAN = "\u001B[36m";

    private void spacer() {
        System.out.println("\n\n\n"); // 3-line spacing before log
    }

    private void footer() {
        System.out.println("\n\n"); // 2-line spacing after log
    }

    public void info(String context, String message) {
        spacer();
        System.out.println(BOLD + GREEN + "[INFO] [" + context + "] - " + message + RESET);
        footer();
    }

    public void debug(String context, String message) {
        spacer();
        System.out.println(BOLD + CYAN + "[DEBUG] [" + context + "] - " + message + RESET);
        footer();
    }

    public void warn(String context, String message) {
        spacer();
        System.out.println(BOLD + YELLOW + "[WARN] [" + context + "] - " + message + RESET);
        footer();
    }

    public void error(String context, String message, Throwable throwable) {
        spacer();
        System.out.println(BOLD + RED + "[ERROR] [" + context + "] - " + message + RESET);
        throwable.printStackTrace();
        footer();
    }

    public void trace(String context, String message) {
        spacer();
        System.out.println(BOLD + BLUE + "[TRACE] [" + context + "] - " + message + RESET);
        footer();
    }
}
