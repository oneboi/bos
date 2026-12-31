package com.oneboi.websockettest.service.bos;
import com.oneboi.websockettest.factory.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/10/31 11:41
 * @description
 */
@Component
public class DynamicRoute {

    private static final Logger LOGGER = LoggerFactory.getLogger(DynamicRoute.class);

    @Autowired
    private RequestMappingHandlerMapping requestMappingHandlerMapping;

    /**
     * 动态添加路由
     * @param url url
     * @param beanName 控制器名称
     * @param methodName 方法名称
     * @param methods 请求方法
     * @throws NoSuchMethodException
     */
    public void addDynamicRoute(String url, String beanName, String methodName, RequestMethod... methods) throws NoSuchMethodException, ClassNotFoundException {
        Class<?> beanClass = Class.forName(beanName);
        addDynamicRoute(url, beanClass, methodName, methods);
    }

    /**
     * 动态添加路由
     * @param url url
     * @param beanClass 控制器类
     * @param methodName 方法名称
     * @param methods 请求方法
     * @throws NoSuchMethodException
     */
    public void addDynamicRoute(String url, Class beanClass, String methodName, RequestMethod... methods) throws NoSuchMethodException {
        ApplicationContext context = requestMappingHandlerMapping.getApplicationContext();
        Object controller = context.getBean(beanClass);
        Optional<Method> first = Arrays.stream(beanClass.getMethods()).filter(m -> m.getName().equals(methodName)).findFirst();
        if (!first.isPresent()) {
            throw new NoSuchMethodException("Method " + methodName + " not found in " + beanClass.getName());
        }
        Method method = first.get();
        // 配置 URL 和请求方法的映射信息
        RequestMappingInfo mappingInfo = RequestMappingInfo
                .paths(url)
                .methods(methods)  // 根据需求指定请求方法
                .options(requestMappingHandlerMapping.getBuilderConfiguration())
                .build();
        // 注册新的 URL 映射
        if (!isUrlMapped(url)) {
            requestMappingHandlerMapping.registerMapping(mappingInfo, controller, method);
        } else {
            String msg = String.format("url: {} 已经存在映射, 请勿重复添加", url);
            LOGGER.info(msg);
            throw new RuntimeException(msg);
        }
    }

    /**
     * 动态移除路由
     * @param url URL
     * @throws RuntimeException
     */
    public void removeDynamicRoute(String url) {
        if (url.indexOf("/")!=0)
            url = "/" + url;
        Map<RequestMappingInfo, HandlerMethod> handlerMethods = requestMappingHandlerMapping.getHandlerMethods();
        String finalUrl = url;
        List<RequestMappingInfo> list = handlerMethods.keySet().stream().toList();
        for (RequestMappingInfo mappingInfo: list) {
            if (mappingInfo.getPatternsCondition() != null && mappingInfo.getPatternsCondition().getPatterns().contains(finalUrl)) {
                requestMappingHandlerMapping.unregisterMapping(mappingInfo);
                LOGGER.debug("已移除 URL 映射: {}", url);
                continue;
            } else if (mappingInfo.getPathPatternsCondition() != null && mappingInfo.getPathPatternsCondition().getDirectPaths().contains(finalUrl)){
                requestMappingHandlerMapping.unregisterMapping(mappingInfo);
                LOGGER.debug("已移除 URL 映射: {}", url);
            }
        }
//        String msg = String.format("URL: %s 未找到映射, 无法移除", url);
//        LOGGER.info(msg);
//        throw new RuntimeException(msg);
    }

    /**
     * 判断某个 URL 是否已经存在映射
     * @param url URL
     * @return
     */
    public boolean isUrlMapped(String url) {
        return requestMappingHandlerMapping.getHandlerMethods().keySet().stream()
                .anyMatch(path -> path.equals(url));
    }

    /**
     * 打印所有映射信息
     */
    public void findMethods() {
        Map<RequestMappingInfo, HandlerMethod> handlerMethods = requestMappingHandlerMapping.getHandlerMethods();
        for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : handlerMethods.entrySet()) {
            RequestMappingInfo mappingInfo = entry.getKey();
            HandlerMethod handlerMethod = entry.getValue();
            // 这里可以打印或处理映射信息和方法
            LOGGER.info("Path: " + mappingInfo);
            LOGGER.info("Method: " + handlerMethod.getMethod());
        }
    }
}
