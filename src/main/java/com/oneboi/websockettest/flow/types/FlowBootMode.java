package com.oneboi.websockettest.flow.types;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/12/7 07:51
 * @description
 */
public enum FlowBootMode {
    HTTP("HTTP"),
    JOB("JOB"),
    FLOW("FLOW"),
    LOOP("LOOP"),
    CDC("CDC"),
    MQ("MQ"),
    CODE("CODE"),
    MANUAL("MANUAL"),
    BATCH("BATCH");

    private String value;

    // 枚举构造器，接收一个字符串值
    FlowBootMode(String value) {
        this.value = value;
    }

    // 获取枚举的字符串值
    public String getValue() {
        return value;
    }

    public static FlowBootMode fromString(String value) {
        if (value != null) {
            for (var x : FlowBootMode.values()) {
                if (value.equalsIgnoreCase(x.getValue())) {
                    return x;
                }
            }
        }
        throw new IllegalArgumentException("未知的启动类型: " + value);
    }
}
