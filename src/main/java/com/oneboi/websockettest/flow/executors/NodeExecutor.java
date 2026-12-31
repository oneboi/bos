package com.oneboi.websockettest.flow.executors;
import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oneboi.websockettest.flow.entity.NodeParameter;
import com.oneboi.websockettest.flow.types.NodeParameterType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static com.oneboi.websockettest.utils.IsUtil.isEmpty;

public abstract class NodeExecutor implements INodeExecutor {

    private static final ObjectMapper RELAXED_OBJECT_MAPPER = new ObjectMapper()
            .configure(JsonReadFeature.ALLOW_UNQUOTED_FIELD_NAMES.mappedFeature(), true)
            .configure(JsonReadFeature.ALLOW_SINGLE_QUOTES.mappedFeature(), true)
            .configure(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS.mappedFeature(), true)
            .configure(JsonReadFeature.ALLOW_TRAILING_COMMA.mappedFeature(), true)
            .configure(JsonReadFeature.ALLOW_JAVA_COMMENTS.mappedFeature(), true);

    protected Map<String, Object> getParams(Flow flow, List<NodeParameter> nodeParameters) {
        return getParams(flow, nodeParameters, NodeParameter::getValue);
    }

    protected Map<String, Object> getParams2(Flow flow, List<NodeParameter> nodeParameters) {
        return getParams(flow, nodeParameters, NodeParameter::getValue2);
    }

    private Map<String, Object> getParams(Flow flow, List<NodeParameter> nodeParameters, Function<NodeParameter, String> valueExtractor) {
        Map<String, Object> data = new HashMap<>();
        for (NodeParameter p : nodeParameters) {
            String name = p.getParam();
            String expression = valueExtractor.apply(p);  // 动态获取表达式
            Object result = expression;
            if (p.getType().equals(NodeParameterType.VARIABLE)) {
                result = flow.getVariableRequired(expression);
            }
            data.put(name, result);
        }
        return data;
    }

    public static boolean isJson(String json) {
        try {
            JsonNode _node = RELAXED_OBJECT_MAPPER.readTree(json);
            if (_node.isObject()) {
                return true;
            } else if (_node.isArray()) {
                return true;
            } return false;
        } catch (Exception e) {
            return false;
        }
    }

    public static Object toJson(Flow flow, Object codeString) {
        if (codeString == null) {
            return new HashMap<>();
        }
        String str = codeString.toString().trim();
        if (str.equals("")) {
            return "";
        }
        String json = flow.replaceVariables(str);
        json = json.replaceAll("^'(.*)'$", "\"$1\"");
        json = fixMissingCommas(json);
        try {
            JsonNode _node = RELAXED_OBJECT_MAPPER.readTree(json);
            if (_node.isObject()) {
                Map<String, Object> data = RELAXED_OBJECT_MAPPER.convertValue(_node, HashMap.class);
                return data;
            }
            else if (_node.isArray()) {
                List<Map<String, Object>> list = RELAXED_OBJECT_MAPPER.convertValue(_node, List.class);
                return list;
            }
            else if (json.startsWith("\"") && json.endsWith("\"")){
                return json.substring(1, json.length() - 1);
            }
            else {
                return json;
            }
        } catch (Exception e) {
            return json;
        }
    }

    public static String fixMissingCommas(String json) {
        if (json == null) return null;
        return json.replaceAll("(?<=[\"\\d\\}\\]true|false|null])\\s*\\n\\s*(?=[\"'\\w]+\\s*:)", ",\n");
    }

    private Object[] getValues(Flow flow, List<NodeParameter> params, Function<NodeParameter, String> valueExtractor) {
        List<Object> list = new ArrayList<>();
        for (NodeParameter p : params) {
            String expression = valueExtractor.apply(p);  // 动态获取表达式
            Object result = expression;
            if (p.getType().equals(NodeParameterType.VARIABLE)) {
                result = flow.getVariableRequired(expression);
            }
            list.add(result);
        }
        return list.toArray(new Object[0]);
    }

    // 直接传入 getValue 方法作为参数
    protected Object[] getValues(Flow flow, List<NodeParameter> params) {
        return getValues(flow, params, NodeParameter::getValue);  // 使用 getValue 方法
    }

    protected Object getValue(Flow flow, NodeParameter param) {
        String expression = param.getValue();
        Object result = expression;
        if (param.getType().equals(NodeParameterType.VARIABLE)) {
            result = flow.getVariableRequired(expression);
        }
        return result;
    }

    protected Object getValue2(Flow flow, NodeParameter param) {
        String expression = param.getValue2();
        Object result = expression;
        if (param.getType().equals(NodeParameterType.VARIABLE)) {
            result = flow.getVariableRequired(expression);
        }
        return result;
    }

    // 直接传入 getValue2 方法作为参数
    protected Object[] getValues2(Flow flow, List<NodeParameter> params) {
        return getValues(flow, params, NodeParameter::getValue2);  // 使用 getValue2 方法
    }

    protected Map<String, Object> inputParms(Flow flow, List<NodeParameter> preParams) {
        Map<String, Object> params = new HashMap<String, Object>();
        if (preParams == null) {
            return params;
        }
        for (var param : preParams) {
            var key = param.getParam();
            var value = param.getValue();
            params.put(key, flow.getVariableRequired(value));
        }
        return params;
    }

    protected String getDataSource(Flow flow,String dataSourceType,  String dataSourceNo) {
        if ("STATIC".equalsIgnoreCase(dataSourceType)) {
            return dataSourceNo;
        } else {
            try {
                String dbName = (String)flow.getVariableRequired(dataSourceNo);
                if (isEmpty(dbName)) {
                    throw new RuntimeException("The obtained dbName is null");
                }
                return dbName;
            } catch (Exception e) {
                throw new RuntimeException(String.format("Failed to obtain data source, please check the variables `%s` in the dynamic data source configuration, error: %s", dataSourceNo, e), e);
            }
        }
    }
}
