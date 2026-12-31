package com.oneboi.websockettest.flow.expression.skill;

import com.resolution.iscb.flow.business.FlowContextHolder;
import com.resolution.iscb.flow.business.entity.Flow;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;


@Slf4j
@Component
public class AwaitAny extends Await implements JexlMethod {

    @Override
    public Class<?> getReturnType() {
        return Boolean.class;
    }

    @Override
    public Object invoke(Object o, Object... objects) {
        return exec(objects);
    }

    @Override
    public boolean isCacheable() {
        return false;
    }

    @Override
    public boolean tryFailed(Object o) {
        return false;
    }

    @Override
    public Object tryInvoke(String s, Object o, Object... objects) throws JexlException.TryFailed {
        return null;
    }

    /**
     * 等待一组异步任务中“任意一个成功完成”。
     *
     * <p>执行语义：</p>
     * <ul>
     *     <li>若在超时时间内，存在至少一个任务正常完成（非异常、非取消），返回 {@code true}；</li>
     *     <li>若全部任务都失败/取消，或等待超时、线程中断、参数不合法，返回 {@code false}；</li>
     *     <li>成功任务的结果会写回当前 {@link Flow}，key 为任务 id，value 为任务结果。</li>
     * </ul>
     *
     * @param args 入参支持：
     *             <ul>
     *                 <li>仅任务 id 列表（使用默认超时）</li>
     *                 <li>任务 id 列表 + 超时配置（毫秒）</li>
     *             </ul>
     * @return 任意任务成功返回 {@code true}，否则返回 {@code false}
     */
    public static boolean exec(Object... args) {
        ParsedArgs parsedArgs;
        try {
            // 统一解析任务 id 与超时参数；参数格式错误直接失败并返回 false。
            parsedArgs = parseArgs(args);
        } catch (IllegalArgumentException e) {
            log.warn("awaitAny: 参数解析失败, {}", e.getMessage());
            return false;
        }
        List<String> taskIds = parsedArgs.taskIds();
        long timeoutMs = parsedArgs.timeoutMs();

        Flow currentFlow = FlowContextHolder.getCurrentFlow();
        if (currentFlow == null) {
            // 当前线程未绑定 Flow，上下文不完整，无法定位异步任务池。
            log.warn("awaitAny: 无法获取当前 Flow 对象");
            return false;
        }
        Map<String, CompletableFuture<Object>> asyncFutures = currentFlow.getAsyncFutures();

        List<CompletableFuture<Object>> futures;
        try {
            // 根据 taskIds 从 Flow 的异步任务池中取出对应 Future；缺失或不合法会抛异常。
            futures = collectFutures(asyncFutures, taskIds);
        } catch (IllegalArgumentException e) {
            log.warn("awaitAny: 收集异步任务失败 {}", e.getMessage());
            return false;
        }

        // pending 仅用于等待阶段：每轮会移除已完成任务，缩小 anyOf 的观察集合。
        List<CompletableFuture<Object>> pending = new ArrayList<>(futures);

        // 使用“绝对截止时间”而非固定 sleep，避免循环内累计误差导致超时不准确。
        long deadlineNanos = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMs);

        while (!pending.isEmpty()) {
            // 每轮都重新计算剩余时间，保证整个方法总等待时长不超过 timeoutMs。
            long remainingNanos = deadlineNanos - System.nanoTime();
            if (remainingNanos <= 0) {
                log.warn("awaitAny: 已超出最大等待时间, taskIds={}, timeout={}ms", taskIds, timeoutMs);
                return false;
            }

            try {
                // 等待 pending 中“任意一个”任务完成（成功、失败或取消都会结束本次等待）。
                CompletableFuture.anyOf(pending.toArray(new CompletableFuture[0]))
                        .get(remainingNanos, TimeUnit.NANOSECONDS);
            } catch (TimeoutException e) {
                // 在剩余时间内仍无任务状态变化，判定超时失败。
                log.warn("awaitAny: 等待超时, taskIds={}, timeout={}ms", taskIds, timeoutMs);
                return false;
            } catch (ExecutionException e) {
                // 某个任务以异常完成：不立即失败，继续等待其他任务成功。
                log.debug("awaitAny: 某个异步任务执行异常, 继续等待其他任务, taskIds={}", taskIds, e.getCause());
            } catch (InterruptedException e) {
                // 响应线程中断：恢复中断标记并返回失败，避免吞掉中断信号。
                Thread.currentThread().interrupt();
                log.warn("awaitAny: 等待被中断, taskIds={}", taskIds);
                return false;
            }

            boolean hasSuccess = false;
            for (int i = 0; i < futures.size(); i++) {
                CompletableFuture<Object> future = futures.get(i);
                if (future.isDone() && !future.isCompletedExceptionally() && !future.isCancelled()) {
                    // 找到正常完成任务：将结果按 taskId 回写到 Flow，供后续表达式节点消费。
                    currentFlow.put(taskIds.get(i), future.getNow(null));
                    asyncFutures.remove(taskIds.get(i));
                    hasSuccess = true;
                }
            }

            if (hasSuccess) {
                // awaitAny 语义：只要有任意成功任务即可立即返回 true。
                return true;
            }

            // 本轮无成功结果，移除已结束任务（失败/取消/成功都算结束），继续等待剩余任务。
            pending.removeIf(CompletableFuture::isDone);
        }

        // 走到这里说明所有任务都结束了，但没有任何一个正常完成。
        log.warn("awaitAny: 所有异步任务均执行失败, taskIds={}", taskIds);
        return false;
    }

}
