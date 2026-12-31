package com.oneboi.websockettest.websocket;

import com.oneboi.websockettest.config.SpringContextHolder;
import com.oneboi.websockettest.entity.User;
import com.oneboi.websockettest.factory.LoggerFactory;
import com.oneboi.websockettest.jwt.JwtService;
import com.oneboi.websockettest.utils.JsonUtil;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;


//WebSocketServer        ← 容器生命周期 + 协议入口（本类）
//        ↓
//WebSocketSessionRegistry   ← 实例内连接索引 + 优雅停机
//      ↓
//WebSocketSessionSender     ← 单连接的串行异步发送
//
//WebSocketServer 是唯一被 Tomcat 容器直接调用的类（@ServerEndpoint），另外两个都是它为解决具体问题而拆出去的协作者。
//它承担四个职责：
//握手鉴权：URL 上带 token，验不过直接拒绝
//连接生命周期管理：open / message / close / error 四个回调
//        消息路由：上行按 action 分发，下行按 connectionId / userId / 全体三种粒度推送
//        优雅停机：Spring 容器关闭时切断所有连接

@ServerEndpoint(value = "/ws/{token}")
@Component
public class WebSocketServer implements ApplicationListener<ContextClosedEvent> {

    private static final Logger log = LoggerFactory.getLogger(WebSocketServer.class);

    /** 背压数量：单个连接允许的未完成消息上限，包含正在发送的一条。 */
    private static final int MAX_PENDING_MESSAGES = 4096;
    /** 在 Session 上保存集群唯一连接标识，供关闭事件反向清理。 */
    private static final String CONNECTION_ID_PROPERTY = WebSocketServer.class.getName() + ".connectionId";
    private static final WebSocketSessionRegistry SESSION_REGISTRY = new WebSocketSessionRegistry();
    private static final JwtService jwtService = SpringContextHolder.getBean(JwtService.class);

    // 用于存储 action 和对应处理方法的映射
    //BiConsumer表示接收两个输入参数、不返回结果的操作。它是 Consumer 的双参数版本，通常通过 Lambda 表达式或方法引用来使用
    //void accept(T t, U u);
    private static final Map<String, BiConsumer<String, Session>> ACTION_HANDLERS = new ConcurrentHashMap<>();

    static {
        registerActionHandler("heartbeat", (message, session) -> {
            String cid = connectionId(session);
            log.debug("WebSocket heartbeat received connectionId={} message={}", cid, message);
            if (!"unknown".equals(cid)) {
                sendToSession(cid, "heartbeat", "pong");
            }
        });
    }

    @OnOpen
    public void onOpen(Session session, @PathParam("token") String token) {
        User user = jwtService.extractUser(token);

        if (user == null) {
            try {
                session.getBasicRemote().sendText(JsonUtil.toJSONString(new Message("verifyError", null)));
            } catch (IOException e) {
                log.warn("Failed to reject WebSocket connection errorType={} errorMessage={}",
                        e.getClass().getName(), e.getMessage());
            }
            try {
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Invalid token"));
            } catch (IOException e) {
                log.warn("Failed to close rejected WebSocket connection errorType={} errorMessage={}",
                        e.getClass().getName(), e.getMessage());
            }
            return;
        }

        Long uid = user.getId();
        // 容器 Session ID 只在单个实例内有效；UUID 用于 Redis 广播后的跨实例精确路由。
        String connectionId = UUID.randomUUID().toString();
        //session.getUserProperties() 是什么
        // session.getUserProperties() 返回一个 Map，用于在会话中存储和检索属性。本质就是一个 Map<String, Object>，由容器（Tomcat）为每条连接创建一份。
        //单个连接私有，不同 Session 之间完全隔离
        //连接建立时创建，连接关闭时随 Session 一起回收

//        它是 jakarta.websocket.Session 提供的一个随连接存活的键值容器：
//        Map<String, Object> getUserProperties();
//        本质就是一个 Map<String, Object>，由容器（Tomcat）为每条连接创建一份。
//        它的定位
//        作用域:单个连接私有，不同 Session 之间完全隔离
//        生命周期:连接建立时创建，连接关闭时随 Session 一起回收
//        类型Map<String, Object>，value 是 Object，取出来要自己转型
//        用途::在容器回调之间传递连接级数据
        session.getUserProperties().put(CONNECTION_ID_PROPERTY, connectionId);

        WebSocketSessionSender sender = WebSocketSessionSender.createPaused(
                connectionId, session, MAX_PENDING_MESSAGES);
        // 先预置 id，再发布到注册表。即使此时发生 broadcast，业务消息也只能排在 id 后面。
        if (!sender.enqueue(JsonUtil.toJSONString(new Message("id", connectionId)))) {
            return;
        }
        if (!SESSION_REGISTRY.register(connectionId, uid, sender)) {
            return;
        }
        log.info("WebSocket connection opened connectionId={} userId={}", connectionId, uid);
        sender.start();
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        try {
            Message msgData = JsonUtil.toObject(message, Message.class);
            if (msgData != null && msgData.action != null) {
                // 根据 action 调用注册的处理方法
                BiConsumer<String, Session> handler = ACTION_HANDLERS.get(msgData.action);
                if (handler != null) {
                    handler.accept(msgData.message, session);
                }
            }
        } catch (Exception e) {
            log.error("WebSocket message handling failed connectionId={} errorType={} errorMessage={}",
                    connectionId(session), e.getClass().getName(), e.getMessage(), e);
        }
    }

    @OnClose
    public void onClose(Session session) {
        String connectionId = connectionId(session);
        if (connectionId != null) {
            SESSION_REGISTRY.unregister(connectionId);
            log.info("WebSocket connection closed connectionId={}", connectionId);
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        if (error == null) {
            log.error("WebSocket error connectionId={} errorType=unknown errorMessage=unknown",
                    connectionId(session));
            return;
        }
        log.error("WebSocket error connectionId={} errorType={} errorMessage={}",
                connectionId(session), error.getClass().getName(), error.getMessage(), error);
    }

    // ========== 发送方法 ==========
    public static void sendToSession(String sessionId, String action, String message) {
        String payload = JsonUtil.toJSONString(new Message(action, message));
        // Redis 会把事件交给所有实例；未持有该 connectionId 的实例在这里自然忽略。
        //根基seesion找到发送者 WebSocketSessionSender 入队 enqueue
        //connectionId → Sender主索引，Redis 广播时按 connectionId 精确投递
        SESSION_REGISTRY.find(sessionId).ifPresent(sender -> sender.enqueue(payload));
    }

    public static void sendToUser(Long userId, String action, String message) {
        String payload = JsonUtil.toJSONString(new Message(action, message));
        SESSION_REGISTRY.findByUser(userId).forEach(sender -> sender.enqueue(payload));
    }

    public static void broadcast(String message) {
        SESSION_REGISTRY.all().forEach(sender -> sender.enqueue(message));
    }

    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        // 先阻止新连接注册，再停止发送器、清空映射并关闭现有 Session。
        SESSION_REGISTRY.closeAll(new CloseReason(CloseReason.CloseCodes.GOING_AWAY,
                "Application shutdown"));
    }
    //封装消息类型
    record Message(String action, String message) {
    }

    /**
     * 注册消息处理方法
     * @param action 消息的 action 标识
     * @param handler 处理方法，接收消息数据和会话对象作为参数
     */
    public static void registerActionHandler(String action, BiConsumer<String, Session> handler) {
        ACTION_HANDLERS.put(action, handler);
    }

    private static String connectionId(Session session) {
        if (session == null) {
            return "unknown";
        }
        Object connectionId = session.getUserProperties().get(CONNECTION_ID_PROPERTY);
        return connectionId instanceof String value ? value : "unknown";
    }

}
