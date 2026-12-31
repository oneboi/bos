package com.oneboi.websockettest.flow.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.oneboi.websockettest.flow.types.NodeParameterType;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class NodeParameter {
    private String param;
    private NodeParameterType type;
    private String value;
    private String value2;
}
