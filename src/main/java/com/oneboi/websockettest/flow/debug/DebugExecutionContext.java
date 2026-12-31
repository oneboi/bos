package com.oneboi.websockettest.flow.debug;


import com.oneboi.websockettest.flow.debug.entity.LoopPathItem;
import com.oneboi.websockettest.flow.debug.entity.NodeDebugResult;
import com.oneboi.websockettest.flow.entity.Node;
import lombok.Getter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class DebugExecutionContext implements Serializable {
    private static final DebugExecutionContext DISABLED = new DebugExecutionContext(false, false, null, List.of());

    @Getter
    private final boolean enabled;
    private final boolean captureNodeEvents;
    private final DebugRunState runState;
    @Getter
    private final List<LoopPathItem> loopPath;
    private final Map<String, NodeDebugResult> nodeResultOverrides = new ConcurrentHashMap<>();

    private DebugExecutionContext(boolean enabled, boolean captureNodeEvents, DebugRunState runState, List<LoopPathItem> loopPath) {
        this.enabled = enabled;
        this.captureNodeEvents = captureNodeEvents;
        this.runState = runState;
        this.loopPath = List.copyOf(loopPath);
    }

    public static DebugExecutionContext disabled() {
        return DISABLED;
    }

    public static DebugExecutionContext enabled(String debugRunId, String sessionId, Long userId) {
        return new DebugExecutionContext(true, true, new DebugRunState(debugRunId, sessionId, userId), List.of());
    }

    public DebugExecutionContext copyForFlow() {
        if (!enabled) {
            return disabled();
        }
        // 副本共享同一次运行的序号和目标会话，但结果覆盖区保持独立，避免并发/嵌套流程互相写脏。
        return new DebugExecutionContext(true, captureNodeEvents, runState, loopPath);
    }

    public DebugExecutionContext withCaptureNodeEvents(boolean capture) {
        if (!enabled) {
            return disabled();
        }
        return new DebugExecutionContext(true, capture, runState, loopPath);
    }

    public DebugExecutionContext appendLoopIteration(String whileNodeId, int iteration) {
        if (!enabled) {
            return disabled();
        }
        List<LoopPathItem> nextPath = new ArrayList<>(loopPath);
        nextPath.add(new LoopPathItem(whileNodeId, iteration));
        return new DebugExecutionContext(true, captureNodeEvents, runState, nextPath);
    }

    public boolean canCapture(Node node) {
        return enabled
                && captureNodeEvents
                && hasBroadcastTarget()
                && node != null
                && node.getProperties() != null
                && !node.getProperties().isAsync();
    }

    public boolean canCaptureOutput(Node node) {
        return enabled
                && captureNodeEvents
                && hasBroadcastTarget()
                && node != null
                && node.getProperties() != null;
    }

    public boolean canBroadcastDebugEvents() {
        return enabled && hasBroadcastTarget();
    }

    public boolean hasBroadcastTarget() {
        // sessionId 只说明浏览器在线；debugRunId 才说明这是用户显式触发的调试运行。
        return getDebugRunId() != null && !getDebugRunId().isBlank()
                && getSessionId() != null && !getSessionId().isBlank();
    }

    public String getDebugRunId() {
        return runState == null ? null : runState.getDebugRunId();
    }

    public String getSessionId() {
        return runState == null ? null : runState.getSessionId();
    }

    public Long getUserId() {
        return runState == null ? null : runState.getUserId();
    }

    public long nextSequence() {
        return runState == null ? 0 : runState.nextSequence();
    }

    public String bindingKey(String nodeId) {
        String path = loopPath.isEmpty()
                ? "root"
                : loopPath.stream().map(LoopPathItem::toKeyPart).collect(Collectors.joining("/"));
        return path + "|" + nodeId;
    }

    public void putNodeResultOverride(String nodeId, NodeDebugResult result) {
        if (enabled && nodeId != null && result != null) {
            nodeResultOverrides.put(bindingKey(nodeId), result);
        }
    }

    public NodeDebugResult getNodeResultOverride(String nodeId) {
        if (!enabled || nodeId == null) {
            return null;
        }
        return nodeResultOverrides.get(bindingKey(nodeId));
    }

}
