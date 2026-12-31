package com.oneboi.websockettest.factory;

import org.slf4j.Logger;

public class LoggerFactory {
    public static Logger getLogger(Class<?> cls) {
        return org.slf4j.LoggerFactory.getLogger(cls);
    }
}
