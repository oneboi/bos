package com.oneboi.websockettest.flow.expression.skill;

import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/11/23 10:40
 * @description
 */
@Component
public class GetConfig implements JexlMethod {
    @Override
    public Class<?> getReturnType() {
        return String.class;
    }

    @Autowired
    private Environment environment;
    @Override
    public Object invoke(Object o, Object... objects) {
        return environment.getProperty(objects[0].toString());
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
