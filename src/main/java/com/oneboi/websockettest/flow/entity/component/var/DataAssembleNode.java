package com.oneboi.websockettest.flow.entity.component.var;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * 数据组装节点
 * 
 * @author lofze
 * @date 2026/02/01 13:45
 * @version 1.0
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DataAssembleNode extends Node {
    private DataAssembleNodeProperties properties;
}