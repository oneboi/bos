package com.oneboi.websockettest.factory;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.redisson.codec.JsonJacksonCodec;

public class CustomJacksonCodec extends JsonJacksonCodec {

    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        // 1. Java 8 日期时间支持
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS); // 使用 ISO-8601 格式

        // 2. 设置字段可见性（包括 private 字段）
        mapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);

        // 3. 禁用默认类型信息（防止反序列化 type id 报错）
        mapper.deactivateDefaultTyping();
    }

    public CustomJacksonCodec() {
        super(mapper);
    }


}