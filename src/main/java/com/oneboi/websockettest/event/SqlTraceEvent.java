package com.oneboi.websockettest.event;


import java.io.Serializable;

/**
 * SQL 追踪事件，用于广播执行的 SQL 信息
 */
public class SqlTraceEvent extends BroadcastEvent<SqlTraceEvent.SqlTraceData> {

    public SqlTraceEvent() {
    }

    public SqlTraceEvent(SqlTraceData message) {
        super(message);
    }

    public static class SqlTraceData implements Serializable {
        private String sql;
        private String params;
        private String traceId;
        private String sessionId;
        private Long startTime;

        public SqlTraceData() {
        }

        public String getSql() {
            return sql;
        }

        public void setSql(String sql) {
            this.sql = sql;
        }

        public String getParams() {
            return params;
        }

        public void setParams(String params) {
            this.params = params;
        }

        public String getTraceId() {
            return traceId;
        }

        public void setTraceId(String traceId) {
            this.traceId = traceId;
        }

        public String getSessionId() {
            return sessionId;
        }

        public void setSessionId(String sessionId) {
            this.sessionId = sessionId;
        }

        public Long getStartTime() {
            return startTime;
        }

        public void setStartTime(Long startTime) {
            this.startTime = startTime;
        }
    }
}
