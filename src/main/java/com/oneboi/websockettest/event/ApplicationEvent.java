package com.oneboi.websockettest.event;

public class ApplicationEvent<T> extends org.springframework.context.ApplicationEvent {
    // 事件消息
    private T message;

    public T getMessage() {
        return message;
    }

    public void setMessage(T message) {
        this.message = message;
    }

    public ApplicationEvent(T message) {
        super(message != null ? message : "default");
        this.message = message;
    }

    public ApplicationEvent(Object source, T message) {
        super(source);
        this.message = message;
    }

    public void publish() {
        EventPublisher.publish(this);
    }
}
