package com.oneboi.websockettest.event;

/**
 * 事件发布接口
 */
public interface IEventPublisher {
    /**
     * 发布广播事件（跨进程/Redis）
     */
    long broadcastEvent(BroadcastEvent<?> event);

    /**
     * 发布本地事件（JVM 内部）
     */
    void publishEvent(LocalEvent<?> event);
}
