package com.oneboi.websockettest.flow.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
//JsonIgnoreProperties 在把 JSON 转成 Java 对象时，忽略 JSON 中 Java 类里没有的字段，不报错。
//即使 User 类里没有 age 字段，反序列化也不会报错，age 会被直接忽略。
public class Point {
    private int x;
    private int y;
}
