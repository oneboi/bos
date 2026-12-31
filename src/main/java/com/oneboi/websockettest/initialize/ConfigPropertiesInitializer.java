package com.oneboi.websockettest.initialize;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;

import java.util.Map;

public class ConfigPropertiesInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        System.out.println("ConfigPropertiesInitializer ---");
        // 获取 ConfigurableEnvironment
        ConfigurableEnvironment environment = applicationContext.getEnvironment();

        // 1. 先读取 application.properties 配置项并设置为系统属性
        setPropertiesFromPropertySources(environment);

        // 2. 获取 spring.profiles.active 配置项
        String activeProfile = System.getProperty(
                "spring.profiles.active",
                environment.getProperty("spring.profiles.active")
        );
        // 3. 如果 spring.profiles.active 存在，则读取指定的配置文件
        if (activeProfile != null) {
//            System.out.println("Active profile: " + activeProfile);
            // 读取并设置 active profile 指定的配置项
            environment.getPropertySources().forEach(propertySource -> {
                // 只处理 Map 类型的 PropertySource（通常为 application.properties 或 application.yml）
                if (propertySource instanceof org.springframework.core.env.MapPropertySource) {
                    Map<String, Object> source = ((org.springframework.core.env.MapPropertySource) propertySource).getSource();

                    // 如果 PropertySource 名称包含 active profile（例如 application-dev.properties）
                    if (propertySource.getName().contains(activeProfile)) {
                        source.forEach((key, value) -> {
                            // 将每个配置项设置为系统属性
                            System.setProperty(key, value.toString());
                        });
                    }
                }
            });

            System.out.println("Configuration properties for active profile '" + activeProfile + "' have been loaded into system properties.");
        } else {
            System.out.println("No active profile found.");
        }
    }

    private void setPropertiesFromPropertySources(ConfigurableEnvironment environment) {
        // 遍历所有 PropertySources，加载配置项
        environment.getPropertySources().forEach(propertySource -> {
            if (propertySource instanceof org.springframework.core.env.MapPropertySource) {
                Map<String, Object> source = ((org.springframework.core.env.MapPropertySource) propertySource).getSource();
                source.forEach((key, value) -> {
                    // 将每个配置项设置为系统属性
                    System.setProperty(key, value.toString());
                });
            }
        });
        System.out.println("All configuration properties from application.properties have been loaded into system properties.");
    }
}
