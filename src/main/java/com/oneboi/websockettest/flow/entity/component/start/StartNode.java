package com.oneboi.websockettest.flow.entity.component.start;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.oneboi.websockettest.flow.entity.Node;
import lombok.Data;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/11/20 21:53
 * @description
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StartNode extends Node {
    private StartNodeProperties properties;
}
