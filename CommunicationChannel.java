package com.exercise4.monitor;

public interface CommunicationChannel {
    void deliver(Notification notification);
    String channelName();
}
