package com.oneboi.websockettest.flow.expression.skill;

import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/12/1 08:19
 * @description
 */
@Component
public class Base64En implements JexlMethod {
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

    public static String exec(String originalString) {
        // 将字符串转换成字节数组
        byte[] originalBytes = originalString.getBytes(StandardCharsets.UTF_8);

        // 使用Base64.Encoder进行编码
        String encodedString = java.util.Base64.getEncoder().encodeToString(originalBytes);

        return encodedString;
    }

    public static String exec(String originalString, String charset) {
        // 将字符串转换成字节数组
        byte[] originalBytes = originalString.getBytes(Charset.forName(charset.toUpperCase()));

        // 使用Base64.Encoder进行编码
        String encodedString = java.util.Base64.getEncoder().encodeToString(originalBytes);

        return encodedString;
    }
}
