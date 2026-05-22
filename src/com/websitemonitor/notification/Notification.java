package com.websitemonitor.notification;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

public class Notification {
    private static final AtomicInteger COUNTER = new AtomicInteger(1);

    private final int notificationId;
    private final String message;
    private LocalDateTime sentAt;

    public Notification(String message) {
        this.notificationId = COUNTER.getAndIncrement();
        this.message = message;
    }

    public int getNotificationId() {
        return notificationId;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public Notification generate() {
        return this;
    }

    public void deliver(CommunicationChannel channel) {
        channel.deliver(this);
        sentAt = LocalDateTime.now();
    }
}