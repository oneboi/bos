package com.oneboi.websockettest.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.oneboi.websockettest.utils.IsUtil.isSimpleType;

public class JsonUtil {
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS.mappedFeature(), true);
    private static final ObjectMapper objectMapperTimestamps = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .enable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS.mappedFeature(), true);
    private static final ObjectMapper objectMapperDebug = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS.mappedFeature(), true);

    static {
        // 设置全局日期格式
        objectMapperDebug.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS"));
    }

    /**
     *
     * @param object
     * @return
     */
    public static String toJSONString(Object object) {
        if (object == null) {
            return null;
        }
        if (isSimpleType(object)) {
            return object.toString();
        }
        try {
            if (object.getClass().isAssignableFrom(IMap.class)) {
                Map<?, ?> map = ((IMap) object).toMap();
                // 将map转换成json字符串
                return objectMapper.writeValueAsString(map);
            }
            return objectMapper.writeValueAsString(object);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    /**
     *
     * @param object
     * @return
     */
    public static String toJSONStringTimestamps(Object object) {
        if (object == null) {
            return null;
        }
        if (isSimpleType(object)) {
            return object.toString();
        }
        try {
            if (object.getClass().isAssignableFrom(IMap.class)) {
                Map<?, ?> map = ((IMap) object).toMap();
                // 将map转换成json字符串
                return objectMapperTimestamps.writeValueAsString(map);
            }
            return objectMapperTimestamps.writeValueAsString(object);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public static String toDebugJSONString(Object object) {
        if (object == null) {
            return null;
        }
        if (isSimpleType(object)) {
            return object.toString();
        }
        try {
            if (object.getClass().isAssignableFrom(IMap.class)) {
                Map<?, ?> map = ((IMap) object).toMap();
                // 将map转换成json字符串
                return objectMapperDebug.writeValueAsString(map);
            }
            return objectMapperDebug.writeValueAsString(object);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public static <T> T toObject(String jsonString, Class<T> clazz) {
        if (clazz.isAssignableFrom(IMapFerry.class)) {
            Object map = toObject(jsonString);
            if (map instanceof Map) {
                T t = objectMapper.convertValue(map, clazz);
                ((IMapFerry) t).transform();
                return t;
            }
        }
        try {
            T data = objectMapper.readValue(jsonString, clazz);
            return data;
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static Object toObject(String jsonString) {
        if (jsonString == null || "".equals(jsonString)) {
            return jsonString;
        }
        try {
            JsonNode _node = objectMapper.readTree(jsonString);
            if (_node.isObject()) {
                Map<String, Object> data = objectMapper.convertValue(_node, HashMap.class);
                return data;
            } else if (_node.isArray()) {
                List<Map<String, Object>> list = objectMapper.convertValue(_node, List.class);
                return list;
            }
            return jsonString;
        } catch (Exception e) {
            return jsonString;
        }
    }

    public static <T> T toObject(String jsonString, TypeReference<T> typeReference) {
        try {
            return objectMapper.readValue(jsonString, typeReference);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static JSONObject parseObject(String json) {
        try {
            JsonNode node = objectMapper.readTree(json);
            return (JSONObject) convertJsonNode(node);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static JSONArray parseArray(String json) {
        try {
            JsonNode node = objectMapper.readTree(json);
            return (JSONArray) convertJsonNode(node);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    static Object convertJsonNode(JsonNode node) {
        if (node.isObject()) {
            JSONObject jsonObject = new JSONObject();
            node.fields().forEachRemaining(entry -> jsonObject.put(entry.getKey(), convertJsonNode(entry.getValue())));
            return jsonObject;
        } else if (node.isArray()) {
            JSONArray jsonArray = new JSONArray();
            for (JsonNode element : node) {
                jsonArray.add(convertJsonNode(element));
            }
            return jsonArray;
        } else if (node.isTextual()) {
            return node.asText();
        } else if (node.isNumber()) {
            return node.numberValue();
        } else if (node.isBoolean()) {
            return node.asBoolean();
        } else {
            return null;
        }
    }
}
