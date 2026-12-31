package com.oneboi.websockettest.utils;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public class IsUtil {
    public static boolean isEmpty(Object obj)
    {
        if (obj != null) {
            //判断是数组
            if (obj.getClass().isArray()) {
                return Array.getLength(obj) == 0;
            } else if (obj instanceof List) {
                return ((List<?>) obj).isEmpty();
            } else if (obj instanceof Map) {
                return ((Map<?, ?>) obj).isEmpty();
            } else if (obj instanceof Set) {
                return ((Set<?>) obj).isEmpty();
            } else if (obj instanceof Collection) {
                return ((Collection<?>) obj).isEmpty();
            }
        }
        return obj == null || "".equals(obj);
    }

    public static void isEmpty(Object obj, String errorMsg)
    {
        if (isEmpty(obj))
            throw new RuntimeException(errorMsg);
    }

    public static void isEmpty(Object obj, Supplier<? extends RuntimeException> exceptionSupplier) {
        requireNonEmpty(obj, exceptionSupplier);
    }

    public static void requireNonEmpty(Object obj, Supplier<? extends RuntimeException> exceptionSupplier) {
        if (isEmpty(obj))
            throw exceptionSupplier.get();
    }

    public static boolean isNotEmpty(Object obj)
    {
        return !isEmpty(obj);
    }

    /**
     * 是否简单数据类型
     * @param obj
     * @return
     */
    public static boolean isSimpleType(Object obj)
    {
        return obj instanceof String || obj instanceof Boolean || obj instanceof Number;
    }

    //是否字符串
    public static boolean isString(Object obj)
    {
        return obj instanceof String;
    }

    /**
     * 是否Long
     * @param str 字符串
     * @return
     */
    public static boolean isLong(String str)
    {
        try
        {
            Long.parseLong(str);
            return true;
        }
        catch (Exception e)
        {
            return false;
        }
    }

    /**
     * 判断是否为数组
     * @param obj
     * @return
     */
    public static boolean isArray(Object obj)
    {
        return obj.getClass().isArray();
    }
}
