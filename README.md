#This is generate by AI Copilot.

# WebsiteMonitor

**WebsiteMonitor** is a simple Java console application that demonstrates a website monitoring system.

The software lets a user register, subscribe to a website URL, choose notification preferences, and then check that website for changes. When the content changes, the system generates a notification and delivers it through simulated channels such as Email, SMS, or Push.

---

## What this project does

This project shows how a website monitor works:

- Users register or login through a basic authentication service.
- Users create website subscriptions, supplying a website URL.
- Users specify notification settings such as check frequency and communication channel.
- The system periodically polls the subscribed website for changes.
- When a change is detected, a notification is created and delivered through enabled channels.
- Subscriptions can be managed, modified, or cancelled.

---

## Main files and purpose

### `src/com/websitemonitor/app/Main.java`
- Entry point for the interactive console application.
- Manages login/registration, subscription creation, menu actions, and on-demand monitoring.
- Writes the monitored URL to `watchlist.txt` for use by the monitor terminal.

### `src/com/websitemonitor/app/MonitorTerminal.java`
- A standalone monitor loop that reads `watchlist.txt` and checks the website periodically.
- Writes detected changes and errors to `notifications.log`.
- Supports switching to a new URL when `watchlist.txt` changes.

### `src/com/websitemonitor/app/NotificationTerminal.java`
- A simple notifier that tails `notifications.log` and prints new notification lines live.

### `src/com/websitemonitor/auth/AuthService.java`
- Handles user registration and login.
- Stores credentials securely in `users.txt` using salted PBKDF2 password hashing.

### `src/com/websitemonitor/model/User.java`
- Represents a user and holds subscription data.
- Prints registration and subscription management information.

### `src/com/websitemonitor/model/Subscription.java`
- Represents a website subscription.
- Stores subscription status, website details, and notification preferences.

### `src/com/websitemonitor/model/NotificationPreference.java`
- Stores frequency and enabled channels for notifications.
- Parses frequency strings such as `10s`, `5m`, `1h`, `hourly`, and `daily`.

### `src/com/websitemonitor/model/Website.java`
- Downloads website HTML content and caches a baseline copy.
- Compares the current content to the cached version to detect changes.

### `src/com/websitemonitor/model/Update.java`
- Represents a detected website update.
- Wraps a timestamp and change summary.

### `src/com/websitemonitor/model/SubscriptionStatus.java`
- Enum used to mark subscriptions as `ACTIVE` or `CANCELED`.

### `src/com/websitemonitor/notification/CommunicationChannel.java`
- Interface for notification channels.
- Defines delivery behavior and channel name.

### `src/com/websitemonitor/notification/Notification.java`
- Creates and sends notifications.
- Tracks a notification ID and sent timestamp.

### Notification channel implementations
- `src/com/websitemonitor/notification/EmailChannel.java`
- `src/com/websitemonitor/notification/SMSChannel.java`
- `src/com/websitemonitor/notification/PushChannel.java`

Each channel prints a simulated delivery message to the console.

---

## Runtime files

- `users.txt` — stores registered users and hashed passwords.
- `watchlist.txt` — stores the current monitored URL for `MonitorTerminal`.
- `notifications.log` — stores notification messages produced by monitoring.

> These files are created or updated automatically when the application runs.

---

## Build & run demo

From the project root, compile all source files and run the main application.

```bash
cd /workspaces/WebsiteMonitor
find src -name "*.java" > sources.txt
javac -d out @sources.txt
```

Run the interactive website monitor:

```bash
java -cp out com.websitemonitor.app.Main
```

Optional separate demo channels:

```bash
java -cp out com.websitemonitor.app.MonitorTerminal 5 10
java -cp out com.websitemonitor.app.NotificationTerminal
```

- `MonitorTerminal` checks the URL in `watchlist.txt` every 5 seconds.
- `NotificationTerminal` tails `notifications.log` and prints new notifications.

---

## Notes

- This project is designed for demonstration and learning.
- Notification channels are simulated and print delivery messages to the console.
- The website change detection compares raw HTML text and uses a cached baseline.
- `Main.java` provides a menu-driven experience for creating subscriptions and managing output files.
