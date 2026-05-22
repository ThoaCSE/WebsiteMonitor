package com.websitemonitor.notification;

public interface CommunicationChannel {
    void deliver(Notification notification);
    String channelName();
}