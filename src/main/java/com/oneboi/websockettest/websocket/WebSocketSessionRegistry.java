package com.oneboi.websockettest.websocket;
import jakarta.websocket.CloseReason;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
/**
 * 管理当前应用实例实际持有的 WebSocket 连接。
 *
 * <p>Redis 消息会到达所有实例，只有能在本注册表中找到 connectionId 的实例才真正发送。</p>
 *
 * 这个类是干什么的
 * WebSocketSessionRegistry 是单个 JVM 实例内的 WebSocket 连接注册表，解决三个问题：
 * 多实例广播去重：Redis Pub/Sub 的消息会发到所有实例，每个实例只把消息发给"自己手上确实持有的连接"，不发的不管。
 * 多维度索引：既能按 connectionId 精确定位一条连接，也能按 userId 找到该用户的所有连接（多端登录场景）。
 * 优雅停机：应用关闭时拒绝新连接、关闭旧连接，且不漏关、不重复关。
 */
final class WebSocketSessionRegistry {

    /** connectionId -> 本地发送器。 */
    // ConcurrentHashMap connectionId → Sender主索引，Redis 广播时按 connectionId 精确投递
    private final ConcurrentHashMap<String, WebSocketSessionSender> senders = new ConcurrentHashMap<>();
    /** userId -> 该用户在本实例上的全部 connectionId。 */
    // ConcurrentHashMap userId → Set<connectionId> 单用户多设备/多标签页，定向推送要一次拿到全部连接
    private final ConcurrentHashMap<Long, Set<String>> userConnections = new ConcurrentHashMap<>();
    /** connectionId -> userId，用于连接关闭时精确清理用户关联。 */
    //connectionId → userId 反向索引：断线时只拿到 connectionId，没有它就无法从 userConnections 里精确删掉那一条
    private final ConcurrentHashMap<String, Long> connectionUsers = new ConcurrentHashMap<>();
    /** 非空表示应用已开始关闭，之后到达的连接必须拒绝，不能遗漏在关闭快照之外。 */
    private CloseReason shutdownReason;
    // 关闭原因，非空表示应用已开始关闭，之后到达的连接必须拒绝，不能遗漏在关闭快照之外
    //shutdownReason 是普通字段，由 synchronized 保护，兼当"是否已关闭"的标志位：null = 运行中，非 null = 关闭中。
    // 一个字段同时承载状态和关闭原因，不需要额外的 volatile boolean shuttingDown

    // 最关键的方法，用于注册连接
    /**
     * 注册连接。
     *
     * @param connectionId 连接 ID
     * @param userId 用户 ID
     * @param sender 发送器
     * @return 如果注册成功返回 true，否则返回 false
     */
    boolean register(String connectionId, Long userId, WebSocketSessionSender sender) {
        CloseReason rejectionReason;
        synchronized (this) {
            // register 与 closeAll 使用同一把锁：连接要么先注册并进入关闭快照，要么被直接拒绝。
            rejectionReason = shutdownReason;
            if (rejectionReason == null) {

                if (senders.putIfAbsent(connectionId, sender) != null) {
                    throw new IllegalStateException("Duplicate WebSocket connectionId: " + connectionId);
                }
                connectionUsers.put(connectionId, userId);
                userConnections.computeIfAbsent(userId, ignored -> ConcurrentHashMap.newKeySet()).add(connectionId);
                return true;
            }
        }
        sender.close(rejectionReason);
        return false;
    }

    Optional<WebSocketSessionSender> find(String connectionId) {
        return Optional.ofNullable(senders.get(connectionId));
    }

    List<WebSocketSessionSender> findByUser(Long userId) {
        Set<String> connectionIds = userConnections.get(userId);
        if (connectionIds == null || connectionIds.isEmpty()) {
            return List.of();
        }
        return connectionIds.stream()
                .map(senders::get)
                .filter(sender -> sender != null)
                .toList();
    }

    Collection<WebSocketSessionSender> all() {
        return List.copyOf(senders.values());
    }

    synchronized void unregister(String connectionId) {
        WebSocketSessionSender sender = senders.remove(connectionId);
        Long userId = connectionUsers.remove(connectionId);
        if (userId != null) {
            Set<String> connectionIds = userConnections.get(userId);
            if (connectionIds != null) {
                connectionIds.remove(connectionId);
                if (connectionIds.isEmpty()) {
                    userConnections.remove(userId, connectionIds);
                }
            }
        }
        if (sender != null) {
            // onClose 时容器已经关闭 Session，这里只终止队列，不重复调用 session.close。
            sender.markClosed();
        }
    }

    void closeAll(CloseReason reason) {
        List<WebSocketSessionSender> snapshot;
        synchronized (this) {
            if (shutdownReason == null) {
                shutdownReason = reason;
            }
            // 先在锁内建立不可再注册的终止状态并清空索引，再到锁外逐个关闭网络连接。
            snapshot = List.copyOf(senders.values());
            senders.clear();
            connectionUsers.clear();
            userConnections.clear();
        }
        snapshot.forEach(sender -> sender.close(reason));
    }
}
