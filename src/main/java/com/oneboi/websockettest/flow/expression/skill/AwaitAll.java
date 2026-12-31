package com.oneboi.websockettest.flow.expression.skill;

import com.resolution.iscb.flow.business.FlowContextHolder;
import com.resolution.iscb.flow.business.entity.Flow;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
public class AwaitAll extends Await implements JexlMethod {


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
     * 等待一组异步任务“全部成功完成”。
     *
     * <p>执行语义：</p>
     * <ul>
     *     <li>若在超时时间内，所有任务均正常完成（非异常、非取消），返回 {@code true}；</li>
     *     <li>任一任务异常、等待超时、线程中断、参数不合法时，返回 {@code false}；</li>
     *     <li>全部任务成功后，会将每个任务结果写回当前 {@link Flow}。</li>
     * </ul>
     *
     * @param args 入参支持：
     *             <ul>
     *                 <li>仅任务 id 列表（使用默认超时）</li>
     *                 <li>任务 id 列表 + 超时配置（毫秒）</li>
     *             </ul>
     * @return 所有任务成功返回 {@code true}，否则返回 {@code false}
     */
    public static boolean exec(Object... args) {
        ParsedArgs parsedArgs;
        try {
            // 统一解析任务 id 与超时参数；参数非法时直接失败。
            parsedArgs = parseArgs(args);
        } catch (IllegalArgumentException e) {
            log.warn("awaitAll 参数解析失败, {}", e.getMessage());
            return false;
        }
        List<String> taskIds = parsedArgs.taskIds();
        long timeoutMs = parsedArgs.timeoutMs();

        Flow currentFlow = FlowContextHolder.getCurrentFlow();
        if (currentFlow == null) {
            // 当前线程没有绑定 Flow，上下文缺失，无法继续处理。
            log.warn("awaitAll: 无法获取当前 Flow 对象");
            return false;
        }
        Map<String, CompletableFuture<Object>> asyncFutures = currentFlow.getAsyncFutures();

        List<CompletableFuture<Object>> futures;
        try {
            // 根据 taskIds 从 Flow 异步任务池中按顺序收集 Future。
            futures = collectFutures(asyncFutures, taskIds);
        } catch (IllegalArgumentException e) {
            log.warn("awaitAll 收集异步任务失败 {}", e.getMessage());
            return false;
        }

        try {
            // awaitAll 语义：等待所有任务完成；任一任务异常会通过 ExecutionException 体现。
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                    .get(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            // 在指定超时内未全部完成，直接失败。
            log.warn("awaitAll: 等待超时, taskIds={}, timeout={}ms", taskIds, timeoutMs);
            return false;
        } catch (ExecutionException e) {
            // 只要有任务异常完成，allOf 即失败，awaitAll 返回 false。
            log.warn("awaitAll: 异步任务执行异常, taskIds={}", taskIds, e.getCause());
            return false;
        } catch (InterruptedException e) {
            // 响应中断并恢复中断标记，避免中断信号被吞掉。
            Thread.currentThread().interrupt();
            log.warn("awaitAll: 等待被中断, taskIds={}", taskIds);
            return false;
        }

        // 能走到这里表示 allOf 已成功；逐个写回结果，保持 taskId 与 futures 下标一一对应。
        for (int i = 0; i < taskIds.size(); i++) {
            String taskId = taskIds.get(i);
            try {
                // join 这里应为无阻塞读取；若出现意外运行时异常则判定失败。
                Object result = futures.get(i).join();
                currentFlow.put(taskId, result);
                asyncFutures.remove(taskId);
            } catch (RuntimeException e) {
                // 结果回写阶段异常（例如 CompletionException）也视作整体失败。
                log.warn("awaitAll: 获取 taskId={} 结果异常", taskId, e);
                return false;
            }
        }

        return true;
    }


}
