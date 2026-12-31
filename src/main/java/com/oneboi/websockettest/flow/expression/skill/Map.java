package com.oneboi.websockettest.flow.expression.skill;

import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/11/22 23:23
 * @description
 */
@Component
public class Map implements JexlMethod {
    @Override
    public Class<?> getReturnType() {
        return String.class;
    }

    @Override
    public Object invoke(Object o, Object... objects) throws Exception {
        return exec((List<java.util.Map<String, Object>>)objects[0], objects[1].toString());
    }

    @Override
    public boolean isCacheable() {
        return false;
    }

    @Override
    public boolean tryFailed(Object o) {
        return false;
    }

    @Override
    public Object tryInvoke(String s, Object o, Object... objects) throws JexlException.TryFailed {
        return null;
    }

    public static List<Object> exec(List<java.util.Map<String, Object>> objects, String keyPath) {
        // 拆分 keyPath，支持多层路径
        String[] keys = keyPath.split("\\.");
        return objects.stream()
                .map(map -> {
                    Object value = map;
                    for (String key : keys) {
                        if (value instanceof java.util.Map) {
                            value = ((java.util.Map<?, ?>) value).get(key);
                        } else {
                            return null; // 路径不匹配，返回 null
                        }
                    }
                    return value;
                })
                .filter(Objects::nonNull) // 过滤掉 null 值
                .collect(Collectors.toList());
    }
}
