package com.websitemonitor.notification;

public class EmailChannel implements CommunicationChannel {
    @Override
    public void deliver(Notification notification) {
        System.out.println("[EMAIL] " + notification.getMessage());
    }

    @Override
    public String channelName() {
        return "Email";
    }
}