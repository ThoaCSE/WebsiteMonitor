package com.websitemonitor.monitor;

import com.websitemonitor.model.NotificationPreference;
import com.websitemonitor.model.Update;
import com.websitemonitor.model.Website;
import com.websitemonitor.notification.CommunicationChannel;
import com.websitemonitor.notification.Notification;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

public class MonitorSystem {
    public void runCheck(Website website) {
        runCheck(website, null);
    }

    public void runCheck(Website website, NotificationPreference preference) {
        boolean hadBaseline = website.hasCachedVersion();

        try {
            boolean changed = website.check();
            if (!hadBaseline) {
                System.out.println("Baseline stored for " + website.getUrl());
                return;
            }

            if (changed) {
                Update update = new Update(LocalDateTime.now(),
                    "Website changed: " + website.getUrl() + " at " + website.getLastChecked())
                    .detect();
                Notification notification = new Notification(update.getChangeSummary()).generate();
                System.out.println(notification.getMessage());

                if (preference == null) {
                    return;
                }

                if (preference.getEnabledChannels().isEmpty()) {
                    System.out.println("No channels enabled. Notification was not delivered.");
                    return;
                }

                for (CommunicationChannel channel : preference.getEnabledChannels()) {
                    notification.deliver(channel);
                    appendNotificationLog("[" + channel.channelName() + "] "
                        + notification.getMessage());
                }
            } else {
                System.out.println("No change detected for " + website.getUrl());
            }
        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void runRepeatedChecks(Website website, int cycles, long intervalMillis) {
        for (int i = 1; i <= cycles; i++) {
            System.out.println("\n[Check " + i + " of " + cycles + "]");
            runCheck(website);

            if (i < cycles) {
                try {
                    Thread.sleep(intervalMillis);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    System.out.println("Monitoring stopped early.");
                    return;
                }
            }
        }
    }

    public void runRepeatedChecks(Website website, NotificationPreference preference,
                                  int cycles, long intervalMillis) {
        for (int i = 1; i <= cycles; i++) {
            System.out.println("\n[Check " + i + " of " + cycles + "]");
            runCheck(website, preference);

            if (i < cycles) {
                try {
                    Thread.sleep(intervalMillis);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    System.out.println("Monitoring stopped early.");
                    return;
                }
            }
        }
    }

    private void appendNotificationLog(String message) {
        try (FileWriter writer = new FileWriter("notifications.log", true)) {
            writer.write(message + System.lineSeparator());
        } catch (IOException ex) {
            System.err.println("Failed to write notifications.log: " + ex.getMessage());
        }
    }
}