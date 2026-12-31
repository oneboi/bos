package com.oneboi.websockettest;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.oneboi.websockettest.mapper")
public class WebsockettestApplication {
    public static void main(String[] args) {
        SpringApplication.run(WebsockettestApplication.class, args);
    }

}
