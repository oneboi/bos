package com.oneboi.websockettest.event;

import java.io.Serial;
import java.io.Serializable;

/**
 * 广播事件基类
 */
public abstract class BroadcastEvent<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    //消息体
    private T message;
    //无参构造函数
    public BroadcastEvent() {
    }
    //有参构造函数
    public BroadcastEvent(T message) {
        this.message = message;
    }
    //获取事件类型
    public String getEventType() {
        return this.getClass().getSimpleName();
    }
    //获取消息体
    public T getMessage() {
        return message;
    }

    public void setMessage(T message) {
        this.message = message;
    }
    //广播事件
    public Long broadcast() {
        return EventPublisherBridge.broadcast(this);
    }
}
