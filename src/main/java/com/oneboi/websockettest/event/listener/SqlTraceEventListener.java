package com.oneboi.websockettest.event.listener;

import com.oneboi.websockettest.event.SqlTraceEvent;
import org.springframework.stereotype.Component;

/**
 * 监听 SQL 追踪事件并将消息转发至 WebSocket（基于 sessionId）
 */
@Component
public class SqlTraceEventListener extends EventListener<SqlTraceEvent> {
    @Override
    public Class<SqlTraceEvent> getBosEventClass() {
        return SqlTraceEvent.class;
    }

    @Override
    public void handleEvent(SqlTraceEvent event) {
        SqlTraceEvent.SqlTraceData data = event.getMessage();
        if (data != null && data.getSessionId() != null) {
            // 将 SQL 执行详情通过 WebSocket 推送给指定会话
            //TODO 需要实现 WebSocketServer 类
            //WebSocketServer.sendToSession(data.getSessionId(), "sqlTrack", JsonUtil.toJSONString(data));
        }
    }
}

