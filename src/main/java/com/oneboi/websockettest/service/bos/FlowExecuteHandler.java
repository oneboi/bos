package com.oneboi.websockettest.service.bos;

import com.oneboi.websockettest.domain.Job;

public interface FlowExecuteHandler {

    void execute(Job job);
}
