package com.oneboi.websockettest.flow.expression;

import org.apache.commons.jexl3.JexlContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/11/22 19:47
 * @description
 */
public class Context implements JexlContext {
    private Map<String, Object> map;

    public Context() {
        this((Map)null);
    }

    public Context(Map<String, Object> vars) {
        this.map = (Map)(vars == null ? new HashMap() : vars);
    }


    public Object get(String name) {
        return this.map.get(name);
    }

    public boolean containsKey(String name) {
        return this.map.containsKey(name);
    }

    public boolean has(String name) {
        return this.map.containsKey(name);
    }

    public void set(String name, Object value) {
//        this.map.put(name, value);
        String[] keys = name.split("\\.");
        setNestedValue(map, keys, 0, value);
    }

    private void setNestedValue(Map<String, Object> currentMap, String[] keys, int index, Object value) {
        if (index == keys.length - 1) {
            // 最后一层，直接设置值
            currentMap.put(keys[index], value);
        } else {
            // 获取当前层级的键
            String key = keys[index];
            Object nextLevel = currentMap.get(key);

            if (nextLevel == null) {
                // 如果当前层级的值为 null，则创建一个新的 Map
                Map<String, Object> newMap = new HashMap<>();
                currentMap.put(key, newMap);
                nextLevel = newMap;
            }

            if (nextLevel instanceof Map) {
                // 如果当前层级的值是 Map，则递归处理下一层
                @SuppressWarnings("unchecked")
                Map<String, Object> nextMap = (Map<String, Object>) nextLevel;
                setNestedValue(nextMap, keys, index + 1, value);
            } else {
                throw new IllegalArgumentException("Key " + key + " does not map to a Map. Cannot set nested value.");
            }
        }
    }

    public List<String> keys() {
        return this.map.keySet().stream().toList();
    }

    public Map<String, Object> getMap() {
        return this.map;
    }

    public void putAll(Map<String, Object> map) {
        this.map.putAll(map);
    }

    public void resetParam(Map<String, Object> map) {
        this.map = map;
    }

    public void remove(String key) {
        this.map.remove(key);
    }
}
