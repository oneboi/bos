package com.oneboi.websockettest.flow.expression.skill;

import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/11/23 09:29
 * @description
 */
@Component
public class CeateInClause implements JexlMethod {
        @Override
        public Class<?> getReturnType() {
            return String.class;
        }

        @Override
        public Object invoke(Object o, Object... objects) throws Exception {
            var list = (List<java.util.Map<String, Object>>)objects[0];
            var keyPath = objects[1].toString();
            List<Object> arr = Map.exec(list, keyPath);
            if (objects.length > 2 && objects[2] != null) {
                return In.exec(arr, objects[2].toString());
            }
            return In.exec(arr, null);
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
