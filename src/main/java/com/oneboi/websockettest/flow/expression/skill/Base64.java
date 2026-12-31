package com.oneboi.websockettest.flow.expression.skill;

import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/11/23 10:40
 * @description
 */
@Component
public class Base64 implements JexlMethod {
    @Override
    public Class<?> getReturnType() {
        return String.class;
    }

    @Override
    public Object invoke(Object o, Object... objects) {
        if (objects.length > 1)
            return exec(objects[0].toString(), objects[1].toString());
        return exec(objects[0].toString());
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

    public static String exec(String e) {
        byte[] appSecretDecodedBytes = java.util.Base64.getDecoder().decode(e);
        String appSecretDecoded = new String(appSecretDecodedBytes);
        return appSecretDecoded;
    }

    public static String exec(String e, String charset) {
        byte[] appSecretDecodedBytes = java.util.Base64.getDecoder().decode(e);
        String appSecretDecoded = new String(appSecretDecodedBytes, Charset.forName(charset.toUpperCase()));
        return appSecretDecoded;
    }
}
