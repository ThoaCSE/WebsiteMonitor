package com.websitemonitor.app;

import com.websitemonitor.auth.AuthService;
import com.websitemonitor.model.NotificationPreference;
import com.websitemonitor.model.Subscription;
import com.websitemonitor.model.User;
import com.websitemonitor.model.Website;
import com.websitemonitor.monitor.MonitorSystem;
import com.websitemonitor.notification.CommunicationChannel;
import com.websitemonitor.notification.EmailChannel;
import com.websitemonitor.notification.PushChannel;
import com.websitemonitor.notification.SMSChannel;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        MonitorSystem monitorSystem = new MonitorSystem();
        AuthService authService = new AuthService("users.txt");

        try (Scanner scanner = new Scanner(System.in)) {
            User user = authenticateUser(scanner, authService);
            user.register();

            Subscription currentSubscription = createSubscription(scanner);
            user.addSubscription(currentSubscription);
            user.specify(currentSubscription.getPreference());
            writeWatchUrl(currentSubscription.getWebsite().getUrl());

            boolean running = true;
            while (running) {
                System.out.println("\n==============================");
                System.out.println("Website Monitor Menu");
                System.out.println("1) Check current website now");
                System.out.println("2) Run auto checks (5 cycles, using configured frequency)");
                System.out.println("3) Add subscription");
                System.out.println("4) Delete subscription");
                System.out.println("5) Toggle channel settings");
                System.out.println("6) Show subscriptions");
                System.out.println("7) Clear watchlist.txt");
                System.out.println("8) Clear notifications.log");
                System.out.println("9) Exit");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1" -> {
                        if (currentSubscription == null) {
                            System.out.println("No active subscription.");
                        } else {
                            monitorSystem.runCheck(currentSubscription.getWebsite(),
                                currentSubscription.getPreference());
                        }
                    }
                    case "2" -> {
                        if (currentSubscription == null) {
                            System.out.println("No active subscription.");
                        } else {
                            long intervalMillis;
                            try {
                                intervalMillis = currentSubscription.getPreference().getFrequencyMillis();
                            } catch (IllegalArgumentException ex) {
                                System.out.println(ex.getMessage());
                                break;
                            }
                            monitorSystem.runRepeatedChecks(currentSubscription.getWebsite(),
                                currentSubscription.getPreference(), 5, intervalMillis);
                        }
                    }
                    case "3" -> {
                        currentSubscription = createSubscription(scanner);
                        user.addSubscription(currentSubscription);
                        user.specify(currentSubscription.getPreference());
                        writeWatchUrl(currentSubscription.getWebsite().getUrl());
                    }
                    case "4" -> currentSubscription = deleteSubscription(scanner, user,
                        currentSubscription);
                    case "5" -> {
                        if (currentSubscription == null) {
                            System.out.println("No active subscription.");
                        } else {
                            toggleChannels(scanner, currentSubscription.getPreference());
                            currentSubscription.modify(currentSubscription.getPreference());
                            printPreference(currentSubscription.getPreference());
                        }
                    }
                    case "6" -> user.manage();
                    case "7" -> {
                        clearFile("watchlist.txt");
                        System.out.println("watchlist.txt cleared.");
                    }
                    case "8" -> {
                        clearFile("notifications.log");
                        System.out.println("notifications.log cleared.");
                    }
                    case "9" -> running = false;
                    default -> System.out.println("Invalid choice. Please choose 1-9.");
                }
            }
        }
    }

    private static User authenticateUser(Scanner scanner, AuthService authService) {
        while (true) {
            System.out.println("\n=== Authentication ===");
            System.out.println("1) Login");
            System.out.println("2) Register");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    String username = promptUsername(scanner);
                    String password = promptPassword(scanner);
                    if (authService.authenticate(username, password)) {
                        return new User(username, username + "@local");
                    }
                    System.out.println("Invalid username or password.");
                }
                case "2" -> {
                    String username = promptUsername(scanner);
                    String password = promptPassword(scanner);
                    String confirm = promptPasswordConfirm(scanner);
                    if (!password.equals(confirm)) {
                        System.out.println("Passwords do not match.");
                        break;
                    }

                    if (authService.register(username, password)) {
                        System.out.println("Registration successful. You are now logged in.");
                        return new User(username, username + "@local");
                    }
                    System.out.println("Username already exists. Please login or choose another.");
                }
                default -> System.out.println("Invalid choice. Please choose 1 or 2.");
            }
        }
    }

    private static String promptUsername(Scanner scanner) {
        while (true) {
            System.out.print("Username: ");
            String username = scanner.nextLine().trim();
            if (!username.isBlank()) {
                return username;
            }
            System.out.println("Username cannot be blank.");
        }
    }

    private static String promptPassword(Scanner scanner) {
        while (true) {
            System.out.print("Password: ");
            String password = scanner.nextLine();
            if (!password.isBlank()) {
                return password;
            }
            System.out.println("Password cannot be blank.");
        }
    }

    private static String promptPasswordConfirm(Scanner scanner) {
        System.out.print("Confirm password: ");
        return scanner.nextLine();
    }

    private static Subscription createSubscription(Scanner scanner) {
        Website website = createWebsite(scanner);
        NotificationPreference preference = createPreference(scanner);
        printPreference(preference);
        return new Subscription(website, preference);
    }

    private static Website createWebsite(Scanner scanner) {
        while (true) {
            System.out.print("Enter website URL: ");
            String input = scanner.nextLine().trim();

            if (!input.isBlank()) {
                Website website = new Website(input);
                if (isAccessible(website)) {
                    return website;
                }
                System.out.println("Please enter the URL again.");
                continue;
            }

            System.out.println("URL cannot be blank.");
        }
    }

    private static boolean isAccessible(Website website) {
        try {
            if (!website.hasCachedVersion()) {
                boolean changed = website.check();
                if (!changed) {
                    System.out.println("Baseline stored for " + website.getUrl());
                }
            }
            return true;
        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
            return false;
        }
    }

    private static NotificationPreference createPreference(Scanner scanner) {
        String frequency = readFrequency(scanner);
        CommunicationChannel channel = chooseChannel(scanner);
        return new NotificationPreference(frequency, channel);
    }

    private static String readFrequency(Scanner scanner) {
        while (true) {
            System.out.print("Enter notification frequency (examples: 10s, 1m, 5m, 1h, hourly, daily): ");
            String value = readNonBlankLine(scanner);
            NotificationPreference probe = new NotificationPreference(value, new EmailChannel());
            try {
                probe.getFrequencyMillis();
                return value;
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    private static CommunicationChannel chooseChannel(Scanner scanner) {
        while (true) {
            System.out.println("Choose initial channel: 1) Email 2) SMS 3) Push");
            System.out.print("Channel: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    return new EmailChannel();
                case "2":
                    return new SMSChannel();
                case "3":
                    return new PushChannel();
                default:
                    System.out.println("Invalid channel choice.");
            }
        }
    }

    private static Subscription deleteSubscription(Scanner scanner, User user,
                                                   Subscription currentSubscription) {
        List<Subscription> subscriptions = user.getSubscriptions();
        if (subscriptions.isEmpty()) {
            System.out.println("No subscriptions to delete.");
            return null;
        }

        user.manage();
        System.out.print("Enter subscription id to delete: ");
        int subscriptionId = readInt(scanner);
        Subscription target = user.findSubscriptionById(subscriptionId);
        if (target == null) {
            System.out.println("Subscription id not found.");
            return currentSubscription;
        }

        target.cancel();
        user.removeSubscriptionById(subscriptionId);
        System.out.println("Subscription " + subscriptionId + " deleted.");

        if (currentSubscription != null
            && currentSubscription.getSubscriptionId() == subscriptionId) {
            Subscription nextActive = subscriptions.isEmpty() ? null : subscriptions.get(0);
            if (nextActive != null) {
                writeWatchUrl(nextActive.getWebsite().getUrl());
                System.out.println("Switched current tracking to subscription "
                    + nextActive.getSubscriptionId());
            } else {
                clearFile("watchlist.txt");
                System.out.println("No active subscription remains.");
            }
            return nextActive;
        }

        return currentSubscription;
    }

    private static void toggleChannels(Scanner scanner, NotificationPreference preference) {
        boolean editing = true;
        while (editing) {
            System.out.println("\nChannel settings for current subscription:");
            printPreference(preference);
            System.out.println("1) Toggle Email");
            System.out.println("2) Toggle SMS");
            System.out.println("3) Toggle Push");
            System.out.println("4) Back");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> preference.toggleEmail();
                case "2" -> preference.toggleSms();
                case "3" -> preference.togglePush();
                case "4" -> editing = false;
                default -> System.out.println("Invalid choice. Please choose 1-4.");
            }
        }
    }

    private static void printPreference(NotificationPreference preference) {
        System.out.println("Preference frequency: " + preference.getFrequency());
        System.out.println("Enabled channels: "
            + (preference.isEmailEnabled() ? "Email " : "")
            + (preference.isSmsEnabled() ? "SMS " : "")
            + (preference.isPushEnabled() ? "Push" : ""));
    }

    private static String readNonBlankLine(Scanner scanner) {
        while (true) {
            String value = scanner.nextLine().trim();
            if (!value.isBlank()) {
                return value;
            }
            System.out.print("Value cannot be blank. Try again: ");
        }
    }

    private static int readInt(Scanner scanner) {
        while (true) {
            String value = scanner.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    private static void writeWatchUrl(String url) {
        File watchFile = new File("watchlist.txt");
        try (FileWriter writer = new FileWriter(watchFile, false)) {
            writer.write(url + System.lineSeparator());
        } catch (IOException ex) {
            System.err.println("Failed to update watchlist.txt: " + ex.getMessage());
        }
    }

    private static void clearFile(String fileName) {
        try (FileWriter writer = new FileWriter(fileName, false)) {
            writer.write("");
        } catch (IOException ex) {
            System.err.println("Failed to clear " + fileName + ": " + ex.getMessage());
        }
    }
}