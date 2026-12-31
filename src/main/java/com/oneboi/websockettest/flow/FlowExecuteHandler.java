package com.oneboi.websockettest.flow;
import com.oneboi.websockettest.domain.Job;
/**
 * 流程执行处理器
 */

public interface FlowExecuteHandler {
    void execute(Job job);
}
