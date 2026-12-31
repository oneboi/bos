package com.oneboi.websockettest.event;
/**
 * 事件发布桥接类
 */
public class EventPublisherBridge {
    /**
     * 事件发布器
     */
    private static IEventPublisher publisher;
    /**
     * 设置事件发布器
     */
    public static void setPublisher(IEventPublisher publisher) {
        EventPublisherBridge.publisher = publisher;
    }
    /**
     * 获取事件发布器
     */
    public static IEventPublisher getPublisher() {
        return publisher;
    }
    /**
     * 广播事件
     */
    public static long broadcast(BroadcastEvent<?> event) {
        if (publisher != null) {
            return publisher.broadcastEvent(event);
        }
        return -1;
    }
    /**
     * 发布事件
     */
    public static void publish(LocalEvent<?> event) {
        if (publisher != null) {
            publisher.publishEvent(event);
        }
    }
}
