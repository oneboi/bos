package com.oneboi.websockettest.flow.expression.skill;

import com.resolution.spring.factory.RedisFactory;
import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.stereotype.Component;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/04/25 10:40
 * @description
 */
@Component
public class RedisSet implements JexlMethod {
    @Override
    public Class<?> getReturnType() {
        return String.class;
    }

    @Override
    public Object invoke(Object o, Object... objects) {
        if (objects.length == 2) {
            return exec((String)objects[0], objects[1]);
        }
        if (objects.length == 3) {
            return exec((String)objects[0], objects[1], Long.parseLong(objects[2].toString()));
        }
        throw new RuntimeException("RedisSet参数错误");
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

    public static Object exec(String key, Object value, long timeout) {
        try {
            RedisFactory.getInstance().set(key, value, timeout);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static Object exec(String key, Object value) {
        try {
            RedisFactory.getInstance().set(key, value, 0L);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
