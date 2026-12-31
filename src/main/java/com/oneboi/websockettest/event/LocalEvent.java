package com.oneboi.websockettest.event;

/**
 * 本地事件基类
 */
public class LocalEvent<T> {
    private T message;

    public LocalEvent() {
    }

    public LocalEvent(T message) {
        this.message = message;
    }

    public T getMessage() {
        return message;
    }

    public void setMessage(T message) {
        this.message = message;
    }

    public void publish() {
        EventPublisherBridge.publish(this);
    }
}
