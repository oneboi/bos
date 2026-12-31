package com.oneboi.websockettest.flow.expression.skill;

import com.resolution.bos.utils.JsonUtil;
import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import static cn.hutool.core.util.ArrayUtil.isArray;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/11/23 10:40
 * @description
 */
@Component
public class ToJson implements JexlMethod {
    @Override
    public Class<?> getReturnType() {
        return String.class;
    }

    @Override
    public Object invoke(Object o, Object... objects) {
        if (objects.length > 1) {
            return exec(objects[0], (Class<?>)objects[1]);
        }
        return exec(objects[0]);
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

    public static Object exec(Object json) {
        try {
            if (json == null || isArray(json) || json instanceof Map || json instanceof List || "".equals(json)
            || !(json instanceof String)) {
                return json;
            }
            return JsonUtil.toObject(json.toString());
        } catch (Exception e) {
            throw e;
        }
    }

    public static <T> T exec(Object json, Class<T> clazz) {
        try {
            if (json == null)
                return null;
            return JsonUtil.toObject(json.toString(), clazz);
        } catch (Exception e) {
            throw e;
        }
    }
}
