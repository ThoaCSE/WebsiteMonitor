package com.websitemonitor.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class User {
    private static final AtomicInteger COUNTER = new AtomicInteger(1);

    private final int userId;
    private final String name;
    private final String email;
    private final List<Subscription> subscriptions;

    public User(String name, String email) {
        this.userId = COUNTER.getAndIncrement();
        this.name = name;
        this.email = email;
        this.subscriptions = new ArrayList<>();
    }

    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public List<Subscription> getSubscriptions() {
        return Collections.unmodifiableList(subscriptions);
    }

    public void register() {
        System.out.println("User registered: " + name + " (" + email + ")");
    }

    public Website provide(String url) {
        System.out.println(name + " provided website: " + url);
        return new Website(url);
    }

    public void specify(NotificationPreference preference) {
        System.out.println(name + " set preference: " + preference.getFrequency()
            + " | channels: "
            + (preference.isEmailEnabled() ? "Email " : "")
            + (preference.isSmsEnabled() ? "SMS " : "")
            + (preference.isPushEnabled() ? "Push" : ""));
    }

    public void manage() {
        System.out.println("Managing subscriptions for " + name + ":");
        for (Subscription subscription : subscriptions) {
            System.out.println("- Subscription " + subscription.getSubscriptionId()
                + " | URL: " + subscription.getWebsite().getUrl()
                + " | Status: " + subscription.getStatus()
                + " | Frequency: " + subscription.getPreference().getFrequency()
                + " | Enabled channels: "
                + (subscription.getPreference().isEmailEnabled() ? "Email " : "")
                + (subscription.getPreference().isSmsEnabled() ? "SMS " : "")
                + (subscription.getPreference().isPushEnabled() ? "Push" : ""));
        }
    }

    public void modify(Subscription subscription) {
        subscription.modify();
    }

    public void cancel(Subscription subscription) {
        subscription.cancel();
    }

    public void addSubscription(Subscription subscription) {
        subscriptions.add(subscription);
    }

    public Subscription findSubscriptionById(int subscriptionId) {
        for (Subscription subscription : subscriptions) {
            if (subscription.getSubscriptionId() == subscriptionId) {
                return subscription;
            }
        }
        return null;
    }

    public boolean removeSubscriptionById(int subscriptionId) {
        return subscriptions.removeIf(subscription ->
            subscription.getSubscriptionId() == subscriptionId);
    }
}