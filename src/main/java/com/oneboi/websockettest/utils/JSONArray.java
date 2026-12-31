package com.oneboi.websockettest.utils;

import java.util.ArrayList;
import java.util.Collection;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2025/3/1 下午2:36
 * @description
 */
public class JSONArray extends ArrayList<Object> {
    public JSONArray() {}

    public JSONArray(Collection<?> collection) {
        super(collection);
    }

    public JSONObject getJSONObject(int index) {
        Object object = get(index);
        if (object == null)
            return null;
        if (object instanceof JSONObject) {
            return (JSONObject) object;
        } else {
            throw new RuntimeException("JSONArray[" + index + "] is not a JSONObject.");
        }
    }

    public JSONArray getJSONArray(int index) {
        Object object = get(index);
        if (object == null)
            return null;
        if (object instanceof JSONArray) {
            return (JSONArray) object;
        } else {
            throw new RuntimeException("JSONArray[" + index + "] is not a JSONArray.");
        }
    }

    public String getString(int i) {
        if (get(i) != null)
            return get(i).toString();
        return null;
    }
}
