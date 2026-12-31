package com.oneboi.websockettest.flow.debug;

import lombok.Getter;

import java.io.Serializable;
import java.util.concurrent.atomic.AtomicLong;

@Getter
public class DebugRunState implements Serializable {
    private final String debugRunId;
    private final String sessionId;
    private final Long userId;
    private final AtomicLong atomicSequence = new AtomicLong();

    public DebugRunState(String debugRunId, String sessionId, Long userId) {
        this.debugRunId = debugRunId;
        this.sessionId = sessionId;
        this.userId = userId;
    }

    public long nextSequence() {
        return atomicSequence.incrementAndGet();
    }
}
