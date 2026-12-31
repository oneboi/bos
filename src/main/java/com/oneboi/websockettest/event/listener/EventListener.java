package com.oneboi.websockettest.event.listener;

import com.oneboi.websockettest.event.BroadcastEvent;
import com.oneboi.websockettest.factory.RedisFactory;
import jakarta.annotation.PostConstruct;


public abstract class EventListener<E extends BroadcastEvent> {
    public abstract Class<E> getBosEventClass();
    // 定义处理事件的方法，确保类型安全
    public abstract void handleEvent(E event);
    public String getEventType() {
        return getBosEventClass().getSimpleName();
    }
    @PostConstruct
    public void init() {
        Class<E> clazz = getBosEventClass();
        String topicName = getEventType();
        //这里监听事件
        RedisFactory.getInstance().listenForEvents(topicName, clazz,
                (channel, msg) -> handleEvent(msg));
    }
}
