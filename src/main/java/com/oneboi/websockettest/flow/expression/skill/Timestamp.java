package com.oneboi.websockettest.flow.expression.skill;

import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2025/3/7 下午12:04
 * @description
 */
@Component
public class Timestamp implements JexlMethod {
    @Override
    public Class<?> getReturnType() {
        return Date.class;
    }

    @Override
    public Object invoke(Object o, Object... objects) {
        return new Date().getTime();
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
}
