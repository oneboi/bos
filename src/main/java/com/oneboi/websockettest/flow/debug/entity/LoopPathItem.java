package com.oneboi.websockettest.flow.debug.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoopPathItem implements Serializable {
    private String whileNodeId;
    private int iteration;

    public String toKeyPart() {
        return whileNodeId + "@" + iteration;
    }
}
