package com.websitemonitor.notification;

public class PushChannel implements CommunicationChannel {
    @Override
    public void deliver(Notification notification) {
        System.out.println("[PUSH] " + notification.getMessage());
    }

    @Override
    public String channelName() {
        return "Push";
    }
}