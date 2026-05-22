package com.websitemonitor.model;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

public class Subscription {
    private static final AtomicInteger COUNTER = new AtomicInteger(1);

    private final int subscriptionId;
    private SubscriptionStatus status;
    private final LocalDateTime createdAt;
    private final Website website;
    private NotificationPreference preference;

    public Subscription(Website website, NotificationPreference preference) {
        this.subscriptionId = COUNTER.getAndIncrement();
        this.status = SubscriptionStatus.ACTIVE;
        this.createdAt = LocalDateTime.now();
        this.website = website;
        this.preference = preference;
    }

    public int getSubscriptionId() {
        return subscriptionId;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Website getWebsite() {
        return website;
    }

    public NotificationPreference getPreference() {
        return preference;
    }

    public void modify() {
        System.out.println("Subscription " + subscriptionId + " updated.");
    }

    public void modify(NotificationPreference newPreference) {
        this.preference = newPreference;
        modify();
    }

    public void cancel() {
        this.status = SubscriptionStatus.CANCELED;
        System.out.println("Subscription " + subscriptionId + " canceled.");
    }
}