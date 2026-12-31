package com.oneboi.websockettest.websocket;

import com.oneboi.websockettest.factory.LoggerFactory;

import jakarta.websocket.CloseReason;
import jakarta.websocket.SendResult;
import jakarta.websocket.Session;

import org.slf4j.Logger;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.atomic.AtomicInteger;

// 1. 这个类是做什么的？
// WebSocketSessionSender 是单个 WebSocket Session 的异步、串行、有背压保护的消息发送器。
// 它主要解决三个问题：
// 问题 1：Tomcat WebSocket 不允许同一 Session 并发发送
// Tomcat 的 Session.getAsyncRemote().sendText(...) 不能在上一次发送尚未完成前再次调用，否则可能抛异常或行为不确定。
// 问题 2：业务线程不能被发送阻塞
// 发送是异步的，业务线程、Redis 订阅线程等只负责“入队”，真正的网络发送由回调驱动。
// 问题 3：慢消费者会导致内存无限增长
// 如果前端消费慢，消息会堆积，必须有限流/背压策略。这里使用：
// 最大待发送消息数 maxPendingMessages
// 超过阈值直接关闭连接（TRY_AGAIN_LATER）

// 2. 核心设计思想
// FIFO 队列 + 单飞行消息（single in-flight）
// pendingMessages：等待发送的消息队列
// sending：是否已有 1 条消息交给 Tomcat
// 只有 sending == false 时才能发送下一条
// 锁外发送，避免死锁
// 所有状态修改都在 stateLock 内完成
// sendText、session.close 都在锁外执行
// 原因：Tomcat 可能同步触发 SendHandler，如果回调里再抢同一把锁就会死锁
// drainWip：避免递归发送导致栈溢出
// 这是这个类最精妙的地方。
// drainWip 是“工作量计数器”
// 回调不直接递归发送下一条
// 只增加 drainWip
// 外层循环统一驱动发送
// 类似 RxJava / Netty 的 wip 模式。
// 暂停启动机制（createPaused + start）
// 用于保证：
// 握手 ID 消息一定是第一条发送的消息
// createPaused()：
// started = false
// 可以入队，但不发送
// start()：
// 标记 started = true
// 触发发送



/**
 * 单个 WebSocket Session 的异步串行发送器。
 *
 * Tomcat 不允许同一 Session 同时执行两次文本发送。这里通过 FIFO 队列和完成回调，
 * 保证上一条消息发送完成后才提交下一条，同时不阻塞业务线程。
 */
final class WebSocketSessionSender {
    // 日志记录器
    private static final Logger log = LoggerFactory.getLogger(WebSocketSessionSender.class);
    // 连接 ID
    private final String connectionId;
    // WebSocket 会话
    private final Session session;
    // 最大待发送消息数
    private final int maxPendingMessages;
    /** 保护队列以及 sending、closed、started 三个状态，不在此锁内调用 sendText。 */
    private final Object stateLock = new Object();
    // 待发送消息队列
    private final Deque<String> pendingMessages = new ArrayDeque<>();
    /**
     * drain 工作量计数器。完成回调可能由容器同步触发，使用循环而不是递归调用发送，
     * 避免消息较多时发生栈溢出。
     */
    private final AtomicInteger drainWip = new AtomicInteger();//drain 执行权 + 工作量计数

    /** true 表示已有一条消息交给容器，但尚未收到 SendHandler 完成回调。 */
    private boolean sending; // 状态 ，一条消息发送中 是否已有 1 条消息在发送中
    /** 发送器的终止状态；进入后不再接受或发送任何消息。 */
    private boolean closed; // 状态 发送器自己标识的状态，什么时候关闭 是否已终止（不可再发送）
    /** false 表示只允许入队、不允许真正发送，主要用于保证握手 id 消息排在队首。 */
    private boolean started; // 是否允许真正发送
    // 构造函数

    /**
     * 构造函数。
     * @param connectionId 连接 ID
     * @param session WebSocket 会话
     * @param maxPendingMessages 最大待发送消息数
     */

    WebSocketSessionSender(String connectionId, Session session, int maxPendingMessages) {
        this(connectionId, session, maxPendingMessages, true);
    }
    // 私有构造函数，允许指定是否启动
    /**
     * 私有构造函数，允许指定是否启动。
     * @param connectionId 连接 ID
     * @param session WebSocket 会话
     * @param maxPendingMessages 最大待发送消息数
     * @param started 是否启动发送器
     */
    private WebSocketSessionSender(String connectionId, Session session, int maxPendingMessages, boolean started) {
        // 参数校验 connectionId 不能为空或空白
        if (connectionId == null || connectionId.isBlank()) {
            throw new IllegalArgumentException("connectionId must not be blank");
        }
        // 参数校验  session 不能为空，maxPendingMessages 必须为正数
        if (session == null) {
            throw new IllegalArgumentException("session must not be null");
        }
        if (maxPendingMessages <= 0) {
            throw new IllegalArgumentException("maxPendingMessages must be positive");
        }
        this.connectionId = connectionId;
        this.session = session;
        this.maxPendingMessages = maxPendingMessages;
        this.started = started;
    }
    /**
     * 创建一个暂停的发送器。
     * @param connectionId 连接 ID
     * @param session WebSocket 会话
     * @param maxPendingMessages 最大待发送消息数
     * @return 暂停的发送器
     *
     *
     */

    static WebSocketSessionSender createPaused(String connectionId, Session session, int maxPendingMessages) {
        // 暂停状态允许先放入 id 消息，再把发送器注册为全局可见，确保 id 永远排在业务消息前面。
        return new WebSocketSessionSender(connectionId, session, maxPendingMessages, false);
    }

    /**
     * 将消息加入当前 Session 的 FIFO 发送队列。
     *
     * <p>该方法可以被业务线程、Redis 订阅线程等多个线程并发调用。所有队列和状态修改都在
     * {@link #stateLock} 内完成，因此消息不会被覆盖或重复取出。真正的网络发送和 Session 关闭
     * 都放在锁外执行，避免容器同步触发回调时再次获取 stateLock 而死锁。</p>
     *
     * <p>返回 {@code true} 表示消息通过入队检查并被接收，不代表浏览器已经收到消息。
     * 实际发送结果由 {@link #handleSendResult(SendResult)} 异步处理。</p>
     *
     * @param message 已完成序列化、需要原样发送给前端的文本消息
     * @return 成功接收入队返回 true；连接关闭或触发背压关闭时返回 false
     */

    /**
     * 将消息加入当前 Session 的 FIFO 发送队列。
     * @param message 已完成序列化、需要原样发送给前端的文本消息
     * @return 成功接收入队返回 true；连接关闭或触发背压关闭时返回 false
     */
    boolean enqueue(String message) {
        if (message == null) {
            throw new IllegalArgumentException("message must not be null");
        }

        /*
         * 这些变量用于把“锁内状态决策”和“锁外副作用”分开：
         * 1. 锁内只决定是否溢出、是否需要触发 drain；
         * 2. 锁外再记录日志、关闭 Session 或调用 requestDrain。
         */
        int queueDepth = 0;// 队列深度
        boolean overflow = false;// 是否溢出
        boolean shouldDrain = false;// 是否需要推进发送
        //stateLock 状态锁
        synchronized (stateLock) {
            // 发送器或底层连接已经关闭时，清掉可能残留的排队消息，调用方可根据 false 停止继续投递。
            if (closed || !session.isOpen()) {
                closed = true;
                // 清空队列
                pendingMessages.clear();
                return false;
            }

            /*
             * 未完成消息 = 队列中等待的消息 + 已提交给 Tomcat 但尚未回调的消息。
             * sending 对应的消息已经从 pendingMessages 中 poll 出，因此必须单独加 1，
             * 否则配置上限为 4096 时，实际可能积压 4097 条。
             */
            int outstandingMessages = pendingMessages.size() + (sending ? 1 : 0);
            if (outstandingMessages >= maxPendingMessages) {
                /*
                 * 当前新消息会成为第 maxPendingMessages + 1 条未完成消息。
                 * 此处不丢旧消息后继续维持连接，而是把发送器转为终止状态、清空队列，
                 * 稍后在锁外以 TRY_AGAIN_LATER 主动关闭慢连接，让前端明确感知异常并重连。
                 */
                closed = true;
                queueDepth = outstandingMessages + 1;
                pendingMessages.clear();
                overflow = true;
            } else {
                // addLast 与 nextMessage 中的 pollFirst 配对，构成严格 FIFO。
                pendingMessages.addLast(message);
                /*
                 * 普通发送器入队后立即发出 drain 信号；暂停发送器只排队，等待 start()。
                 * shouldDrain 只是“需要尝试推进”的信号，不表示本线程一定会执行网络发送，
                 * requestDrain 会通过 drainWip 选出唯一的 drain 执行者。
                 */
                shouldDrain = started;
            }
        }

        if (overflow) {
            // session.close 可能触发 onClose 等容器回调，所以必须在 stateLock 外调用。
            log.warn("WebSocket send queue overflow connectionId={} queueDepth={} maxPendingMessages={}",
                    connectionId, queueDepth, maxPendingMessages);

            closeSession(new CloseReason(CloseReason.CloseCodes.TRY_AGAIN_LATER,
                    "WebSocket send queue overflow"));
            return false;
        }

        if (shouldDrain) {
            // 这里只发出推进信号；若已有消息正在发送，真正的下一次发送会由完成回调继续触发。
            requestDrain();
        }
        return true;
    }

    /**
     * 启动暂停发送器。
     *
     * <p>WebSocketServer 会先将 id 消息放入暂停队列，再把发送器注册到全局注册表，最后调用本方法。
     * 在注册到调用 start 的间隙，即使并发收到广播，广播消息也只会追加在 id 后面且不会提前发送。</p>
     */
    void start() {
        boolean shouldDrain;
        synchronized (stateLock) {
            if (closed || started) {
                return;
            }
            started = true;
            shouldDrain = !pendingMessages.isEmpty();
        }
        if (shouldDrain) {
            requestDrain();
        }
    }

    void close(CloseReason reason) {
        boolean shouldClose;
        synchronized (stateLock) {
            shouldClose = !closed;
            closed = true;
            pendingMessages.clear();
        }
        if (shouldClose) {
            closeSession(reason);
        }
    }

    void markClosed() {
        synchronized (stateLock) {
            closed = true;
            pendingMessages.clear();
        }
    }

    Session session() {
        return session;
    }

    /**
     * 请求推进一次发送队列。
     *
     * <p>多个入队线程和 SendHandler 回调都可能同时调用该方法。drainWip 同时承担两种职责：</p>
     * <ol>
     *     <li>从 0 增加到 1 的调用者取得 drain 执行权；</li>
     *     <li>非 0 时的增量表示执行期间又出现了新的推进请求。</li>
     * </ol>
     *
     * <p>Tomcat 在某些情况下可能在 sendText 调用栈内同步执行完成回调。如果回调直接递归发送下一条，
     * 大量消息会导致调用栈持续增长。这里的回调只增加 drainWip，最外层循环读取新增工作量后继续处理，
     * 因此无论回调同步还是异步，都不会递归发送。</p>
     */
    private void requestDrain() {
        // 返回非 0 说明已有 drain 执行者；本次 getAndIncrement 已留下工作信号，无需再启动一个循环。
        if (drainWip.getAndIncrement() != 0) {
            return;
        }

        // missed 表示当前执行者准备消费的工作信号数量，初始包含自己取得执行权的这一次请求。
        int missed = 1;
        do {
            /*
             * 每轮最多提交一条消息。若已有消息正在异步发送，nextMessage 会返回 null；
             * 等该消息的完成回调把 sending 改为 false 并再次调用 requestDrain 后，队列才会继续。
             */
            String nextMessage = nextMessage();
            if (nextMessage != null) {
                send(nextMessage);
            }
            /*
             * 扣除本轮已观察到的信号。结果大于 0 表示循环期间又有入队或同步回调发生，继续循环；
             * 结果为 0 表示当前没有遗漏的推进请求，可以释放 drain 执行权。
             */
            missed = drainWip.addAndGet(-missed);
        } while (missed != 0);
    }

    /**
     * 在锁内完成“队首等待消息 -> 当前发送中消息”的原子状态迁移。
     *
     * @return 可以提交给容器的队首消息；无需发送时返回 null
     */
    private String nextMessage() {
        synchronized (stateLock) {
            // closed 阻止终止后的发送；sending 阻止同一 Session 同时存在两条 in-flight 消息。
            if (closed || sending) {
                return null;
            }
            if (!session.isOpen()) {
                closed = true;
                pendingMessages.clear();
                return null;
            }
            String message = pendingMessages.pollFirst();
            if (message != null) {
                // 必须在释放锁和调用 sendText 之前标记，其他线程此时入队也只能排队，不能并发发送。
                sending = true;
            }
            // 这里只修改状态；真正的 sendText 在释放 stateLock 后执行，防止同步回调导致死锁。
            return message;
        }
    }

    /**
     * 在状态锁外把消息提交给 Tomcat。
     *
     * <p>sendText 同步抛出的异常由 catch 处理；成功返回只表示容器接受了发送任务，最终结果仍以
     * SendHandler 回调为准。在收到成功回调前，sending 始终保持 true。</p>
     */
    private void send(String message) {
        try {
            session.getAsyncRemote().sendText(message, this::handleSendResult);
        } catch (Exception e) {
            fail(e);
        }
    }

    /**
     * 处理当前 in-flight 消息的完成结果。
     *
     * <p>失败时终止整个发送器，避免跳过失败消息后继续发送造成前端事件序列断裂；成功时先在锁内
     * 释放 sending 状态，再在锁外请求发送下一条。</p>
     */
    private void handleSendResult(SendResult result) {
        if (result == null || !result.isOK()) {
            Throwable error = result == null
                    ? new IllegalStateException("WebSocket send returned no result")
                    : result.getException();
            fail(error == null ? new IllegalStateException("WebSocket send failed") : error);
            return;
        }

        synchronized (stateLock) {
            sending = false;
            if (closed) {
                pendingMessages.clear();
                return;
            }
        }
        // 只有容器确认上一条发送成功后，才允许取出下一条消息。
        requestDrain();
    }

    /**
     * 将同步发送异常或异步发送失败统一转换为终止状态。
     * 先在锁内阻止后续入队并清空积压消息，再在锁外记录错误和关闭 Session。
     */
    private void fail(Throwable error) {
        int queueDepth;
        synchronized (stateLock) {
            if (closed) {
                return;
            }
            closed = true;
            sending = false;
            queueDepth = pendingMessages.size();
            pendingMessages.clear();
        }

        log.error("WebSocket send failed connectionId={} queueDepth={} errorType={} errorMessage={}",
                connectionId, queueDepth, error.getClass().getName(), error.getMessage(), error);
        closeSession(new CloseReason(CloseReason.CloseCodes.UNEXPECTED_CONDITION,
                "WebSocket send failed"));
    }

    private void closeSession(CloseReason reason) {
        try {
            if (session.isOpen()) {
                session.close(reason);
            }
        } catch (IOException e) {
            log.warn("Failed to close WebSocket session connectionId={} errorType={} errorMessage={}",
                    connectionId, e.getClass().getName(), e.getMessage(), e);
        }
    }
}
