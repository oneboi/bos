package com.oneboi.websockettest.flow.types;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/11/21 10:17
 * @description
 */
public enum NodeParameterType {
    @JsonProperty("variable")
    VARIABLE("variable"),
    @JsonProperty("fixed")
    FIXED("fixed");

    private String value;

    // 枚举构造器，接收一个字符串值
    NodeParameterType(String value) {
        this.value = value;
    }

    // 获取枚举的字符串值
    public String getValue() {
        return value;
    }

    // 静态方法，用于根据字符串转换为枚举
    public static CodeType fromString(String value) {
        if (value != null) {
            for (CodeType codeType : CodeType.values()) {
                if (value.equalsIgnoreCase(codeType.name())) {
                    return codeType;
                }
            }
        }
        throw new IllegalArgumentException("未知的参数类型: " + value);
    }
}
