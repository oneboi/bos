package com.oneboi.websockettest.flow.expression.skill;

import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/11/22 23:23
 * @description
 */
@Component
public class In implements JexlMethod {
    @Override
    public Class<?> getReturnType() {
        return String.class;
    }

    @Override
    public Object invoke(Object o, Object... objects) throws Exception {
        var list = (List)objects[0];
        if (objects.length > 1 && objects[1] != null && !"".equals(objects[1])) {
            return exec(list, objects[1].toString());
        }
        return exec(list, null);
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

    public static String exec(List<Object> values, String fieldName) {
        if (values == null || values.isEmpty()) {
            return null;
        }
        String inClause = values.stream()
                .map(value -> "'" + value.toString().replace("'", "''") + "'")
                .collect(Collectors.joining(", "));
        if (fieldName != null && !fieldName.isEmpty()) {
            return " " + fieldName + " in (" + inClause + ")";
        }
        return " (" + inClause + ")";
    }
}
