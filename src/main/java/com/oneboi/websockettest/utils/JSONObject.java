package com.oneboi.websockettest.utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2025/3/1 下午2:35
 * @description
 */
public class JSONObject extends LinkedHashMap<String, Object> {
    public JSONObject() {}

    public JSONObject(Map<String, Object> map) {
        super(map);
    }

    public JSONObject getJSONObject(String key) {
        if (get(key) != null)
            return (JSONObject)get(key);
        return null;
    }

    public JSONArray getJSONArray(String key) {
        if (get(key) != null) {
            if (get(key) instanceof JSONArray){
                return (JSONArray)get(key);
            }else if (get(key) instanceof ArrayList<?>){
                return new JSONArray((Collection<?>) get(key));
            }

        }
        return null;
    }

    public String getString(String key) {
        if (get(key) != null)
            return get(key).toString();
        return null;
    }

    public Integer getInteger(String key){
        if (get(key) != null){
            return (Integer) get(key);
        }
        return null;
    }

    public Long getLong(String key) {
        if (get(key) != null){
            Object value = get(key);
            if (value instanceof Integer){
                return ((Integer) value).longValue();
            }
            return (Long) get(key);
        }
        return null;
    }

    public Boolean getBoolean(String key) {
        if (get(key) != null){
            return (Boolean) get(key);
        }
        return null;
    }
}