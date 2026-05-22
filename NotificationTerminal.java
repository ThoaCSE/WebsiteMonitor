package com.exercise4.monitor;

import java.io.File;
import java.io.RandomAccessFile;

public class NotificationTerminal {
    public static void main(String[] args) throws Exception {
        File file = new File("notifications.log");
        if (!file.exists()) {
            file.createNewFile();
        }

        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            long pointer = raf.length();
            raf.seek(pointer);
            System.out.println("Listening for notifications in " + file.getAbsolutePath());
            while (true) {
                String line = raf.readLine();
                if (line == null) {
                    Thread.sleep(500);
                    continue;
                }
                String decoded = new String(line.getBytes("ISO-8859-1"), "UTF-8");
                System.out.println("[NOTIFIER] " + decoded);
            }
        }
    }
}
