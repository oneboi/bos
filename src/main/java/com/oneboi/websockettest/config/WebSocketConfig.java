package com.oneboi.websockettest.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

// 配置类，用于启用WebSocket支持
@Configuration
public class WebSocketConfig {
    @Bean
    // 注册ServerEndpointExporter，用于扫描@ServerEndpoint注解的类
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }
}
