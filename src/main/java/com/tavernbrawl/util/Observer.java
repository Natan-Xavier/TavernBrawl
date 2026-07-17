package com.tavernbrawl.util;

public interface Observer {
    void onEventTriggered(String eventType, Object source, Object context);
}