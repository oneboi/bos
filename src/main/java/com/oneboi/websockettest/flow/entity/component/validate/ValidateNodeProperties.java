package com.oneboi.websockettest.flow.entity.component.validate;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class ValidateNodeProperties extends NodeProperties {
    private String sourceExpression = "body";
    private Map<String, Map<String, Object>> rules = new LinkedHashMap<>();
    private List<ValidateGroup> validateGroups = new ArrayList<>();
    private boolean failFast = true;
    private boolean interruptOnFail = true;
    private String failureResponseExpression;

    @Data
    public static class ValidateGroup {
        private String sourceType = "EXPRESSION";
        private String sourceExpression;
        /**
         * 来源数据形态。默认 OBJECT；ARRAY 为逐元素校验，历史配置中的 LIST 同样按数组处理。
         * 保持字符串类型以兼容已持久化的流程 JSON。
         */
        private String sourceDataType = "OBJECT";
        /** 数组来源为空时的提示；未配置时由执行器使用来源表达式生成默认文案。 */
        private String sourceEmptyMessage;
        /** 字段路径到规则定义的映射，键可包含 [] 通配段。 */
        private Map<String, Map<String, Object>> rules = new LinkedHashMap<>();
    }
}
