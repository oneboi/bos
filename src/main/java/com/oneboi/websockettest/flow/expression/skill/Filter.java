package com.oneboi.websockettest.flow.expression.skill;

import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.JexlScript;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/12/1 16:29
 * @description
 */
@Component
public class Filter implements JexlMethod {
    @Override
    public Class<?> getReturnType() {
        return String.class;
    }

    @Override
    public Object invoke(Object o, Object... objects) {
        // 修复：补全 return 语句
        // 注意：JEXL 传入的参数可能存在类型转换，建议加上防御性检查
        // 修复：补全 return 语句
        // 注意：JEXL 传入的参数可能存在类型转换，建议加上防御性检查
        if (objects == null || objects.length < 2) {
            throw new IllegalArgumentException("过滤需要两个参数： list、(x)-> x.key == '2924'");
        }
        if (!(objects[1] instanceof JexlScript)){
            throw new IllegalArgumentException("第二个参数必须为表达式");
        }
        List<?> list = (List<?>) objects[0];
        JexlScript predicate = (JexlScript)objects[1];
        return exec(list, predicate);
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

    public static <T> List<T> exec(List<T> listOfMaps, JexlScript lambda) {
        return listOfMaps.stream().filter(x -> (boolean) lambda.execute(null, x)).toList();
    }
}
