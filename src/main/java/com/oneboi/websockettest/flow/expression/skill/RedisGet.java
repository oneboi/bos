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
public class RedisGet implements JexlMethod {
    @Override
    public Class<?> getReturnType() {
        return String.class;
    }

    @Override
    public Object invoke(Object o, Object... objects) {
        return exec((String)objects[0]);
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

    public static Object exec(String key) {
        return RedisFactory.getInstance().get(key);
    }
}
