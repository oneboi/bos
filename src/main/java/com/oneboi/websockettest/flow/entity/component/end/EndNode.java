package com.oneboi.websockettest.flow.entity.component.end;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.oneboi.websockettest.flow.entity.Node;
import lombok.Data;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/11/22 21:29
 * @description
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EndNode extends Node {
    private EndNodeProperties properties;
}