package com.oneboi.websockettest.flow.expression.skill;

import com.resolution.domain.DynamicModel;
import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import static com.resolution.bos.utils.IsUtil.isEmpty;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/11/23 10:40
 * @description
 */
@Component
public class GetAppAttr implements JexlMethod {
    @Override
    public Class<?> getReturnType() {
        return String.class;
    }

    @Autowired
    private Environment environment;
    @Override
    public Object invoke(Object o, Object... objects) {
        isEmpty(objects[1], "app属性key不能为空");
        DynamicModel app = GetApp.exec(objects[0]);
        return app.get(objects[1].toString());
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
