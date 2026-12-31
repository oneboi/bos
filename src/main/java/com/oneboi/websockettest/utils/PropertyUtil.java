package com.oneboi.websockettest.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/10/28 20:30
 * @description
 */
public class PropertyUtil {
    /**
     * 属性改变的监听器列表
     */
    static List<Propertychanged> propertyChangeds = new ArrayList<Propertychanged>();
    static {
        // 获取原始的 System 属性
        Properties originalProperties = System.getProperties();
        // 创建代理属性对象
        Properties proxyProperties = new Properties() {
            @Override
            public synchronized Object setProperty(String key, String value) {
                /**
                 * 遍历监听器列表，调用每个监听器的 propertyChanged 方法
                 */
                for (Propertychanged propertyChanged : propertyChangeds) {
                    propertyChanged.propertyChanged(key, System.getProperty(key), value);
                }
                // 调用原始属性对象的方法
                return super.setProperty(key, value);
            }
        };
        // 将原始属性复制到代理对象
        proxyProperties.putAll(originalProperties);
        // 替换 System 属性为代理对象
        System.setProperties(proxyProperties);
    }

    /**
     * 添加属性改变的监听器
     * @param propertychanged
     */
    static public void addPropertyChanged(Propertychanged propertychanged) {
        propertyChangeds.add(propertychanged);
    }
    /**
     * 获取系统属性，如果未找到则抛出异常
     * @param key 属性名
     * @return
     */
    public static String getRequiredProperty(String key) {
        String value = System.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("缺少必需的系统属性: " + key);
        }
        return value;
    }

    /**
     * 获取系统属性，如果未找到则返回默认值
     * @param key 属性名
     * @param defaultValue 默认值
     * @return
     */
    public static String getProperty(String key, String defaultValue) {
        return System.getProperty(key, defaultValue);
    }

    /**
     * 获取布尔类型的系统属性，如果未找到则返回默认值
     * @param key 属性名
     * @param defaultValue 默认值
     * @return
     */
    public static Boolean getBoolean(String key, Boolean defaultValue) {
        String value = System.getProperty(key);
        if (value == null) {
            return defaultValue;
        } else {
            return Boolean.parseBoolean(value);
        }
    }


    /**
     * 获取整数类型的系统属性，如果未找到则返回默认值
     * @param key 属性名
     * @param defaultValue 默认值
     * @return
     */
    public static Integer getInteger(String key, Integer defaultValue) {
        String value = System.getProperty(key);
        if (value == null) {
            return defaultValue;
        } else {
            return Integer.parseInt(value);
        }
    }

    /**
     * 获取长整类型的系统属性，如果未找到则返回默认值
     * @param key 属性名
     * @param defaultValue 默认值
     * @return
     */
    public static Long getLong(String key, Long defaultValue) {
        String value = System.getProperty(key);
        if (value == null) {
            return defaultValue;
        } else {
            return Long.parseLong(value);
        }
    }

    /**
     * 获取浮点类型的系统属性，如果未找到则返回默认值
     * @param key 属性名
     * @param defaultValue 默认值
     * @return
     */
    public static Float getFloat(String key, Float defaultValue) {
        String value = System.getProperty(key);
        if (value == null) {
            return defaultValue;
        } else {
            return Float.parseFloat(value);
        }
    }

    /**
     * 获取双精度类型的系统属性，如果未找到则返回默认值
     * @param key 属性名
     * @param defaultValue 默认值
     * @return
     */
    public static Double getDouble(String key, Double defaultValue) {
        String value = System.getProperty(key);
        if (value == null) {
            return defaultValue;
        } else {
            return Double.parseDouble(value);
        }
    }

    /**
     * 设置系统属性
     * @param key 属性名
     * @param value 值
     * @return
     */
    public static String setProperty(String key, String value) {
        return System.setProperty(key, value);
    }

    /**
     * 属性改变的监听器
     */
    public interface Propertychanged {
        void propertyChanged(String key, String oldValue, String newValue);
    }
}
