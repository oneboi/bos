package com.oneboi.websockettest.domain;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Job {

    /**
     * 任务ID
     */
    private String jobId;

    /**
     * 任务类型
     */
    private String jobType;

    /**
     * 任务名称
     */
    private String jobName;

    /**
     * 流程编码
     */
    private String flowNo;

    /**
     * 任务启动方式
     */
    private String startupType;

    /**
     * 任务负载
     */
    private String payload;

    /**
     * 链路追踪上下文
     */
    private TraceContext traceContext;

    /**
     * 任务优先级 默认100.00
     */
    private Double priority = 100.00;

    /**
     * 任务重试次数 默认0
     */
    private Integer retryCount = 0;


    /**
     * 任务超时时间 （秒）
     * -1 表示永不超时
     * 默认永不超时
     */
    private Integer timeoutSeconds = -1;

    /**
     * 任务创建时间
     */
    private LocalDateTime createTime;

    /**
     * 任务开始执行时间
     */
    private LocalDateTime startTime;

    /**
     * 任务完成时间
     */
    private LocalDateTime completeTime;

    /**
     * 最后更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 任务状态
     */
    private JobStatus status;

    /**
     * 是否已经重试
     */
    private Boolean hasRetried = false;

    /**
     * 执行服务器ID
     */
    private String serverId;

    /**
     * 所属模块
     */
    private String module;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 错误代码
     */
    private String errorCode;

    @Data
    public static class TraceContext {
        /**
         * 链路追踪ID
         */
        private String traceId;
        /**
         * 用户名
         */
        private String userName;
        /**
         * 用户ID
         */
        private String userId;
        /**
         * 会话ID
         */
        private String sessionId;
    }

    public enum JobStatus {
        PENDING,    // 待执行
        PROCESSING, // 执行中
        COMPLETED,  // 已完成
        RETRIED,    // 已重试
        REMOVED,    // 已移除
        FAILED,     // 失败
        TIMEOUT,    // 超时
        CANCELLED,   // 已取消
        RETRY_FAILED // 重试失败
    }

    /**
     * 生成任务优先级
     *
     * 当前时间越靠后 反转后的值越小 任务优先级越低
     * 规则：
     *  任务优先级 = 传入的优先级 + 当前时间戳反转值（去除前三位，保留后10位）/ 1e10
     *  任务基于天调度
     *  1天的时间戳数量级为 0.8 * 10^8
     *  时间戳的数量级为 1.7 * 10^12
     *  后10位足够区分同一优先级的任务顺序
     * @param priority 优先级
     * @return 任务优先级
     */
    public static Double generatePriority(Double priority) {
        long currentTimeMillis = System.currentTimeMillis();
        // 去除时间戳的前三位，保留后10位
        long afterFix = currentTimeMillis % 10_000_000_000L;
        long reverseTimestamp = 10_000_000_000L - afterFix;
        return priority + (reverseTimestamp / 1e10);
    }

    /**
     * 顺序生成任务优先级
     * 当前时间越靠后  任务优先级越高
     * @param priority 优先级
     * @return 任务优先级
     */
    public static Double generatePriorityOrder(Double priority) {
        long currentTimeMillis = System.currentTimeMillis();
        // 去除时间戳的前三位，保留后10位
        long afterFix = currentTimeMillis % 10_000_000_000L;
        return priority + (afterFix / 1e10);
    }

    public static String getStatusName(String status) {
        return switch (status) {
            case "PENDING" -> "待执行";
            case "PROCESSING" -> "执行中";
            case "COMPLETED" -> "已完成";
            case "RETRIED" -> "已重试";
            case "FAILED" -> "失败";
            case "REMOVED" -> "已移除";
            case "CANCELLED" -> "已取消";
            case "TIMEOUT" -> "超时";
            case "RETRY_FAILED" -> "重试失败";
            default -> "未知状态";
        };

    }
}