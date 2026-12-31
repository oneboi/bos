package com.oneboi.websockettest.flow.debug.entity;
import lombok.Data;
import java.io.Serializable;

@Data
public class NodeDebugResult implements Serializable {
    private String type;
    private String summary;
    private Object data;
    private boolean truncated;
    private String message;

    public static NodeDebugResult of(String type, String summary, Object data, boolean truncated) {
        NodeDebugResult result = new NodeDebugResult();
        result.setType(type);
        result.setSummary(summary);
        result.setData(data);
        result.setTruncated(truncated);
        return result;
    }

    public static NodeDebugResult message(String type, String summary, String message) {
        NodeDebugResult result = of(type, summary, null, false);
        result.setMessage(message);
        return result;
    }

    public static NodeDebugResult disabledOutput() {
        return message("Disabled", "结果输出已关闭", "该节点已关闭结果输出");
    }
}
