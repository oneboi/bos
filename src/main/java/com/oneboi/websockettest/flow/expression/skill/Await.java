package com.oneboi.websockettest.flow.expression.skill;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

public abstract class Await {

    /**
     * 默认超时时间（毫秒）5 分钟
     */
    private static final long DEFAULT_TIMEOUT_MS = 5 * 60 * 1000L;

    private static final Pattern TIMEOUT_PATTERN = Pattern.compile("\\d+[smhd]");

    /**
     * 解析参数
     *
     * @param args 参数列表
     * @return 解析结果
     */
    protected static ParsedArgs parseArgs(Object[] args) {
        if (args == null || args.length == 0) {
            throw new IllegalArgumentException("至少需要一个 taskId 参数");
        }

        List<String> taskIds = new ArrayList<>();
        long timeoutMs = DEFAULT_TIMEOUT_MS;
        for (Object arg : args) {
            if (arg == null) {
                throw new IllegalArgumentException("参数不允许为 null");
            }
            String str = arg.toString().trim();
            if (str.isEmpty()) {
                throw new IllegalArgumentException("参数不允许为空字符串");
            }

            if (isTimeoutString(str)) {
                timeoutMs = parseTimeout(str);
            } else {
                taskIds.add(str);
            }
        }

        if (taskIds.isEmpty()) {
            throw new IllegalArgumentException("至少需要一个 taskId 参数");
        }
        return new ParsedArgs(taskIds, timeoutMs);
    }

    /**
     * 收集异步任务
     *
     * @param asyncFutures 异步任务容器
     * @param taskIds      任务 ID 列表
     * @return 异步任务列表
     */
    protected static List<CompletableFuture<Object>> collectFutures(
            Map<String, CompletableFuture<Object>> asyncFutures,
            List<String> taskIds
    ) {
        if (asyncFutures == null) {
            throw new IllegalArgumentException("异步任务容器为空");
        }

        List<CompletableFuture<Object>> futures = new ArrayList<>(taskIds.size());
        for (String taskId : taskIds) {
            CompletableFuture<Object> future = asyncFutures.get(taskId);
            if (future == null) {
                throw new IllegalArgumentException("未找到 taskId=" + taskId + " 对应的异步任务 Future");
            }
            futures.add(future);
        }
        return futures;
    }

    private static boolean isTimeoutString(String str) {
        return TIMEOUT_PATTERN.matcher(str).matches();
    }

    /**
     * 解析超时时间
     *
     * @param str 超时时间字符串
     * @return 超时时间（毫秒）
     */
    private static long parseTimeout(String str) {
        char unit = str.charAt(str.length() - 1);
        long value = Long.parseLong(str.substring(0, str.length() - 1));
        if (value <= 0) {
            throw new IllegalArgumentException("超时时间必须大于 0: " + str);
        }

        long multiplier = switch (unit) {
            case 's' -> 1000L;
            case 'm' -> 60_000L;
            case 'h' -> 3_600_000L;
            case 'd' -> 86_400_000L;
            default -> throw new IllegalArgumentException("不支持的时间单位: " + unit);
        };

        try {
            return Math.multiplyExact(value, multiplier);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("超时时间过大: " + str, e);
        }
    }

    protected static final class ParsedArgs {
        private final List<String> taskIds;
        private final long timeoutMs;

        private ParsedArgs(List<String> taskIds, long timeoutMs) {
            this.taskIds = taskIds;
            this.timeoutMs = timeoutMs;
        }

        public List<String> taskIds() {
            return taskIds;
        }

        public long timeoutMs() {
            return timeoutMs;
        }
    }
}
