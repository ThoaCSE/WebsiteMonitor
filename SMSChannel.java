package com.exercise4.monitor;

public class SMSChannel implements CommunicationChannel {
    @Override
    public void deliver(Notification notification) {
        System.out.println("[SMS] " + notification.getMessage());
    }

    @Override
    public String channelName() {
        return "SMS";
    }
}
