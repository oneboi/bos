package com.oneboi.websockettest.flow.executors;
import com.oneboi.websockettest.flow.entity.Node;

public interface INodeExecutor {
    Object execute(Flow flow, Node node);
}
