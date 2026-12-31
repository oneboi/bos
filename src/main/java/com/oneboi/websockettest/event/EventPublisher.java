package com.oneboi.websockettest.event;

import com.oneboi.websockettest.config.SpringContextHolder;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class EventPublisher implements IEventPublisher {

    @PostConstruct
    public void init() {
        EventPublisherBridge.setPublisher(this);
    }

    /**
     * 实现接口方法：发布广播事件
     */
    @Override
    public long broadcastEvent(BroadcastEvent<?> event) {
        return broadcast(event);
    }

    /**
     * 实现接口方法：发布本地事件
     */
    @Override
    public void publishEvent(LocalEvent<?> event) {
        publish(event);
    }

    /**
     * 静态方法：发布广播事件
     */
    public static long broadcast(BroadcastEvent<?> event) {
        if (event != null) {
            //TODO
            //return RedisFactory.getInstance().publishEvent(event.getEventType(), event);
        }
        return -1;
    }

    /**
     * 静态方法：发布本地事件
     * 将 LocalEvent 封装为 Spring 的 ApplicationEvent 并发布
     */
    public static void publish(LocalEvent<?> event) {
        if (event != null) {
            SpringContextHolder.publishEvent(new ApplicationEvent<>(event));
        }
    }

    /**
     * 兼容代码：直接发布 Spring 原生事件或被包装的普通对象
     */
    public static void publish(Object event) {
        if (event instanceof org.springframework.context.ApplicationEvent ae) {
            SpringContextHolder.publishEvent(ae);
        } else if (event instanceof LocalEvent<?> le) {
            publish(le);
        } else {
            SpringContextHolder.publishEvent(new ApplicationEvent<>(event));
        }
    }
}