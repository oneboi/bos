package com.oneboi.websockettest.flow.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class NodeProperties {
    private String taskId;
    private String taskName;
    //    private int width;
//    private int height;
    private int waitTime;
    private boolean exceptionContinue = false;
    private boolean debugResult = true;
    private boolean errorRoute = false;
    /**
     * 节点执行条件，表达式为空时默认执行
     */
    private String executeCondition;
    /**
     * 是否退出流程
     */
    private boolean exit = false;

    /**
     * 是否异步执行当前节点（仅当前节点生效）
     */
    private boolean async = false;

    /**
     * 异步任务组ID
     */
    private Long asyncGroupId;

    /**
     * 异步任务提交超时时间（秒），0 表示不超时
     */
    private long submitTimeoutSeconds = 0;

    /**
     * 异步执行当前节点超时时间（秒），0 表示不限制
     */
    private long executeTimeoutSeconds = 0;


}