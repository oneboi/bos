package com.oneboi.websockettest.flow.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Edge implements Serializable {
    private String id;
    private String type;
    private EdgeProperties properties;
    private String sourceNodeId;
    private String targetNodeId;
    private Point startPoint;
    private Point endPoint;
    private List<Point> pointsList;
    private byte runState = 0;
    private boolean succeeded = false;
}
