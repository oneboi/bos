package com.oneboi.websockettest.flow.types;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/11/20 22:23
 * @description
 */
public enum BodyType {
    JSON("JSON"),
    FROMDATA("from-data"),
    FORM_URLENCODED("x-www-form-urlencoded");

    private String value;

    // 枚举构造器，接收一个字符串值
    BodyType(String value) {
        this.value = value;
    }

    // 获取枚举的字符串值
    public String getValue() {
        return value;
    }

    // 静态方法，用于根据字符串转换为枚举
    public static CodeType fromString(String value) {
        if (value != null) {
            value = value.replaceAll("-", "");
            for (CodeType codeType : CodeType.values()) {
                if (value.equalsIgnoreCase(codeType.name())) {
                    return codeType;
                }
            }
        }
        throw new IllegalArgumentException("未知的Body参数: " + value);
    }
}