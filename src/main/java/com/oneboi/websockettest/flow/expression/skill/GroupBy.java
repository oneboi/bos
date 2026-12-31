package com.oneboi.websockettest.flow.expression.skill;

import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/12/1 16:29
 * @description
 */
@Component
public class GroupBy implements JexlMethod {
    @Override
    public Class<?> getReturnType() {
        return String.class;
    }

    @Override
    public Object invoke(Object o, Object... objects) {
        return exec((List<java.util.Map<String, Object>>)objects[0], (String)objects[1]);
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

    public static java.util.Map<Object, List<java.util.Map<String, Object>>> exec(List<java.util.Map<String, Object>> listOfMaps, String key) {
        java.util.Map<Object, List<java.util.Map<String, Object>>> groupedBy = listOfMaps.stream()
                 .collect(Collectors.groupingBy(map -> map.get(key)));
        return groupedBy;
    }
}

