package com.oneboi.websockettest.flow.entity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.oneboi.websockettest.flow.entity.component.end.EndNode;
import com.oneboi.websockettest.flow.entity.component.start.StartNode;
import com.oneboi.websockettest.flow.entity.component.validate.ValidateNode;
import com.oneboi.websockettest.flow.entity.component.var.DataAssembleNode;
import com.oneboi.websockettest.flow.executors.NodeExecutor;
import com.oneboi.websockettest.utils.Timer;
import lombok.Data;

import java.io.Serializable;

@Data
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = StartNode.class, name = "start-node"),
        @JsonSubTypes.Type(value = EndNode.class, name = "end-node"),
        @JsonSubTypes.Type(value = DataAssembleNode.class, name = "var-node"),
        @JsonSubTypes.Type(value = ValidateNode.class, name = "validate-node"),
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class Node implements Serializable {
    private String id;
    private String type;
    private int x;
    private int y;
    private Text text;
    private byte runState = 0;
    private boolean succeeded = false;
    private NodeProperties properties;
    private RuntimeException exception;
    private Timer timer;

    private void startTiming() {
        timer = Timer.begin();
    }

    public Object execute(Flow flow) {
        startTiming();
        NodeExecutor executor;
        try {
            executor = SpringUtil.getBean(BusinessExecutor.class).getNodeExecutor(type);
        } catch (Exception e) {
            throw new RuntimeException("未找到对应节点类型：" + type + "的执行器。\n" + e.getMessage());
        }
        return executor.execute(flow, this);
    }

    public Node() {
        type = this.getClass().getSimpleName().replaceAll("([a-z])([A-Z0-9])", "$1-$2")
                .replaceAll("([0-9])([A-Za-z])", "$1-$2")
                .toLowerCase();
    }

    public void throwException(Exception e) {
        if (e instanceof RuntimeException)
            throw (RuntimeException) e;
        else
            throw new RuntimeException(e);
    }

    public void startWaitTime() {
        int waitTime = getProperties().getWaitTime();
        if (waitTime > 0) {
            try {
                Thread.sleep(waitTime);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public void stopTiming() {
        if (timer != null) {
            timer.end();
        }
    }

    public String getDurationString() {
        if (timer != null)
            return timer.getDurationString();
        return "";
    }
}