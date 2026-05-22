package com.websitemonitor.model;

import com.websitemonitor.notification.CommunicationChannel;
import com.websitemonitor.notification.EmailChannel;
import com.websitemonitor.notification.PushChannel;
import com.websitemonitor.notification.SMSChannel;
import java.util.ArrayList;
import java.util.List;

public class NotificationPreference {
    private String frequency;
    private CommunicationChannel channel;
    private boolean emailEnabled;
    private boolean smsEnabled;
    private boolean pushEnabled;

    public NotificationPreference(String frequency, CommunicationChannel channel) {
        specify(frequency, channel);
        this.emailEnabled = channel instanceof EmailChannel;
        this.smsEnabled = channel instanceof SMSChannel;
        this.pushEnabled = channel instanceof PushChannel;
    }

    public String getFrequency() {
        return frequency;
    }

    public CommunicationChannel getChannel() {
        return channel;
    }

    public boolean isEmailEnabled() {
        return emailEnabled;
    }

    public boolean isSmsEnabled() {
        return smsEnabled;
    }

    public boolean isPushEnabled() {
        return pushEnabled;
    }

    public void toggleEmail() {
        emailEnabled = !emailEnabled;
    }

    public void toggleSms() {
        smsEnabled = !smsEnabled;
    }

    public void togglePush() {
        pushEnabled = !pushEnabled;
    }

    public List<CommunicationChannel> getEnabledChannels() {
        List<CommunicationChannel> enabledChannels = new ArrayList<>();
        if (emailEnabled) enabledChannels.add(new EmailChannel());
        if (smsEnabled) enabledChannels.add(new SMSChannel());
        if (pushEnabled) enabledChannels.add(new PushChannel());
        return enabledChannels;
    }

    public long getFrequencyMillis() {
        String value = frequency == null ? "" : frequency.trim().toLowerCase();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Frequency cannot be blank.");
        }

        if (value.matches("\\d+[smh]")) {
            long amount = Long.parseLong(value.substring(0, value.length() - 1));
            char unit = value.charAt(value.length() - 1);
            return switch (unit) {
                case 's' -> amount * 1000L;
                case 'm' -> amount * 60_000L;
                case 'h' -> amount * 3_600_000L;
                default -> throw new IllegalArgumentException("Unsupported frequency unit.");
            };
        }

        if (value.equals("hourly")) {
            return 3_600_000L;
        }
        if (value.equals("daily")) {
            return 86_400_000L;
        }

        throw new IllegalArgumentException(
            "Invalid frequency format. Use values like 10s, 1m, 5m, 1h, hourly, or daily.");
    }

    public void specify(String frequency, CommunicationChannel channel) {
        if (frequency == null || frequency.isBlank()) {
            throw new IllegalArgumentException("Frequency cannot be blank");
        }
        if (channel == null) {
            throw new IllegalArgumentException("Channel cannot be null");
        }
        this.frequency = frequency;
        this.channel = channel;
    }
}