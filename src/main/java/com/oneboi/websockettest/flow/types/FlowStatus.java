package com.oneboi.websockettest.flow.types;

import lombok.Getter;

@Getter
public enum FlowStatus {
    QUEUED(0, "排队中"),
    RUNNING(1, "执行中"),
    ASYNC_RUNNING(2, "主流程完成，异步任务执行中"),
    COMPLETED(3, "全部完成"),
    PARTIAL_FAILED(4, "部分失败"),
    FAILED(5, "失败"),
    CANCELLED(6, "已取消");

    private final int code;
    private final String desc;

    FlowStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static FlowStatus fromCode(int code) {
        for (FlowStatus s : values()) {
            if (s.code == code) return s;
        }
        throw new IllegalArgumentException("未知的流程状态: " + code);
    }

    public boolean isTerminal() {
        return this == COMPLETED
                || this == PARTIAL_FAILED
                || this == FAILED
                || this == CANCELLED;
    }
}
