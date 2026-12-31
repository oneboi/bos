```java
BroadcastEvent 本身的“发送”只是桥接，真正通过 Redisson RTopic（Redis 发布/订阅） 广播到所有应用实例。
1. 事件定义与入口
bos-bridge/.../event/BroadcastEvent.java
- 抽象类，实现 Serializable，持有 T message。
- getEventType() 返回 this.getClass().getSimpleName()，即事件类简单名作为 Redis topic 名，例如 DebugWebSocketEvent、SqlTraceEvent、ReloadFlowEvent。
- broadcast() 直接委托给桥接器：
public Long broadcast() {
    return EventPublisherBridge.broadcast(this);
}
2. 桥接发布（解耦 bos-bridge 与 Spring/Redis 实现）
bos-bridge/.../event/EventPublisherBridge.java
- 持有静态 IEventPublisher publisher。
- EventPublisherBridge.setPublisher(publisher) 在 Spring 启动时由 com.resolution.spring.event.EventPublisher 的 @PostConstruct init() 注入（EventPublisher.java:23-26）。
- broadcast(event)：publisher != null 时调用 publisher.broadcastEvent(event)；未初始化时返回 -1。
IEventPublisher 定义 broadcastEvent(BroadcastEvent<?>)`（跨进程）和 `publishEvent(LocalEvent<?>)（进程内）。
3. 实际发布到 Redis
bos-spring-boot3/.../event/EventPublisher.java:30-45
public long broadcastEvent(BroadcastEvent<?> event) {
    return broadcast(event);
}

public static long broadcast(BroadcastEvent<?> event) {
    if (event != null) {
        return RedisFactory.getInstance().publishEvent(event.getEventType(), event);
    }
    return -1;
}
bos-spring-boot3/.../factory/RedisFactory.java
public <T> long publishEvent(String topicName, T message) {
    RTopic topic = redissonClient.getTopic(topicName);
    return topic.publish(message);
}
- 通过 Redisson RTopic 把整个事件对象发布到以事件类名为名的频道。
- 返回值是收到该消息的订阅者数量（Redisson publish 返回 long）。
4. 订阅与消费
bos-spring-boot3/.../event/EventListener.java
- 抽象基类，子类用 @Component 声明并通过 getBosEventClass() 指定事件类型。
- @PostConstruct init() 自动订阅：
String topicName = getEventType(); // 事件简单类名
RedisFactory.getInstance().listenForEvents(topicName, clazz,
    (channel, msg) -> handleEvent(msg));
- RedisFactory.listenForEvents：
RTopic topic = redissonClient.getTopic(topicName);
return topic.addListener(type, listener);
- Redisson 收到消息后按 type 反序列化，回调 handleEvent(event)。
现有监听器：
- DebugWebSocketEventListener → DebugWebSocketEvent → WebSocketServer.sendToSession(sessionId, action, message)
- SqlTraceEventListener → SqlTraceEvent → WebSocketServer.sendToSession(sessionId, "sqlTrack", ...)
- ReloadFlowListener → ReloadFlowEvent → WebSocketServer.sendToUser(userId, "refreshFlow", ...)
5. 完整调用链（以流程调试为例）
NodeDebugEventPublisher.broadcast(...)
  -> new DebugWebSocketEvent(sessionId, "flowNodeDebug", json).broadcast()
  -> EventPublisherBridge.broadcast(event)
  -> EventPublisher.broadcastEvent(event)
  -> RedisFactory.publishEvent("DebugWebSocketEvent", event)
  -> Redisson RTopic.publish(event)   // 发布到 Redis
  -> 每个应用实例的 EventListener 订阅收到
  -> DebugWebSocketEventListener.handleEvent(event)
  -> WebSocketServer.sendToSession(sessionId, "flowNodeDebug", json)
  -> WebSocketSessionRegistry.find(sessionId)
  -> WebSocketSessionSender.enqueue(json)
  -> 异步 sendText 推给对应前端
6. 关键特点
- 所有实例都会收到广播（包括发布者自身所在实例），没有定向投递，各实例只处理自己能匹配的连接：sendToSession 找不到该 connectionId、sendToUser 找不到该 userId 时直接忽略，因此只有持有连接的实例真正向前端发送。
- 跨实例能力依赖 Redis：可水平扩展多实例部署，WebSocket 连接可落在任一实例。
- 与本地事件区分：LocalEvent 走 EventPublisher.publish → Spring ApplicationEvent 进程内发布，不会跨实例；只有 BroadcastEvent 走 Redis 广播。
- 事件类必须可序列化且字段/类型可被 Redisson 编解码（默认编解码器），订阅端按具体事件 Class<E> 反序列化
```

