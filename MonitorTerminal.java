package com.exercise4.monitor;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class MonitorTerminal {
    public static void main(String[] args) throws Exception {
        int interval = 5;
        int cycles = 0; // 0 -> infinite

        if (args.length > 0) interval = Integer.parseInt(args[0]);
        if (args.length > 1) cycles = Integer.parseInt(args[1]);

        File watchFile = new File("watchlist.txt");
        String currentUrl = readFirstNonEmptyLine(watchFile);
        long watchLastModified = 0L;

        if (watchFile.exists()) {
            watchLastModified = watchFile.lastModified();
        }

        if (currentUrl == null) {
            System.out.println("No URL found. Run Main.java first and enter a URL there.");
            return;
        }

        Website website = new Website(currentUrl);

        System.out.println("Monitoring " + website.getUrl() + " every " + interval + "s"
            + (cycles > 0 ? " for " + cycles + " cycles" : " (ctrl+C to stop)"));

        File notifFile = new File("notifications.log");
        if (!notifFile.exists()) notifFile.createNewFile();

        int ran = 0;
        while (cycles == 0 || ran < cycles) {
            // watch for updates to watchlist.txt
            if (watchFile.exists()) {
                long lm = watchFile.lastModified();
                if (lm != watchLastModified) {
                    String newUrl = readFirstNonEmptyLine(watchFile);
                    watchLastModified = lm;
                    if (newUrl == null) {
                        currentUrl = null;
                        website = null;
                        System.out.println("[MONITOR] watchlist.txt is empty. Waiting for a new URL.");
                    } else if (!newUrl.equals(currentUrl)) {
                        currentUrl = newUrl;
                        website = new Website(currentUrl);
                        System.out.println("[MONITOR] Switched to new URL: " + currentUrl);
                    }
                }
            }

            if (website == null) {
                Thread.sleep(interval * 1000L);
                ran++;
                continue;
            }

            boolean hadBaseline = website.hasCachedVersion();
            try {
                boolean changed = website.check();
                if (!hadBaseline) {
                    System.out.println("[MONITOR] Baseline stored for " + website.getUrl());
                } else if (changed) {
                    String message = "Website changed: " + website.getUrl() + " at " + website.getLastChecked();
                    System.out.println("[MONITOR] " + message);
                    appendToFile(notifFile, message + System.lineSeparator());
                } else {
                    System.out.println("[MONITOR] No change for " + website.getUrl());
                }
            } catch (RuntimeException ex) {
                String msg = "[MONITOR] Error: " + ex.getMessage();
                System.out.println(msg);
                appendToFile(notifFile, msg + System.lineSeparator());
            }

            ran++;
            if (cycles == 0 || ran < cycles) Thread.sleep(interval * 1000L);
        }

        System.out.println("Monitor finished.");
    }

    private static void appendToFile(File f, String text) {
        try (FileWriter fw = new FileWriter(f, true)) {
            fw.write(text);
        } catch (IOException e) {
            System.err.println("Failed to write notification: " + e.getMessage());
        }
    }

    private static String readFirstNonEmptyLine(File f) {
        try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) return line.trim();
            }
            return null;
        } catch (IOException e) {
            System.err.println("Failed to read watchlist: " + e.getMessage());
            return null;
        }
    }
}
