package com.oneboi.websockettest.flow.expression.skill;

import com.resolution.bos.utils.JsonUtil;
import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.apache.commons.text.StringEscapeUtils;
import org.springframework.stereotype.Component;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/11/23 10:40
 * @description
 */
@Component
public class ToJsonString implements JexlMethod {
    @Override
    public Class<?> getReturnType() {
        return String.class;
    }

    @Override
    public Object invoke(Object o, Object... objects) throws Exception {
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

    public static String exec(Object json) {
        if(json == null ) {
            return null;
        }
        if (json instanceof String) {
            return StringEscapeUtils.escapeJson(json.toString());
        }
        return JsonUtil.toJSONStringTimestamps(json);
    }
}
