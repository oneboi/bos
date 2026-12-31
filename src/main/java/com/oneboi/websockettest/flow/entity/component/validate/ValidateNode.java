package com.oneboi.websockettest.flow.entity.component.validate;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ValidateNode extends Node {
    private ValidateNodeProperties properties;
}
