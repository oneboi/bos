package com.oneboi.websockettest.runner;

import com.oneboi.websockettest.controller.bos.DynamicController;
import com.oneboi.websockettest.entity.OpenApi;
import com.oneboi.websockettest.factory.LoggerFactory;
import com.oneboi.websockettest.mapper.bos.OpenApiMapper;
import com.oneboi.websockettest.service.bos.DynamicRoute;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMethod;
import java.util.List;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/10/31 13:51
 * @description
 */
@Component
public class DynamicRouteRunner implements ApplicationRunner, Ordered {

    @Autowired
    private OpenApiMapper openApiMapper;
    @Autowired
    private DynamicRoute dynamicRoute;

    private static final Logger LOGGER = LoggerFactory.getLogger(DynamicRouteRunner.class);

    @Override
    public void run(ApplicationArguments args) {
        System.out.println("xxxxxxxxxxxxxxx");
        // 在Spring Boot启动前执行的逻辑
        LOGGER.debug("应用程序即将启动，开始初始化已配置动态路由...");
//        dynamicRoute.addDynamicRoute("/api/test", DynamicController.class, "index", RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE);
        //LazyList<DynamicModel> baseOpenApis = QueryHelper.findAll("baseOpenApis");
        List<OpenApi> baseOpenApis = openApiMapper.selectList(null);

        for (OpenApi baseOpenApi : baseOpenApis) {
            // 获取apiPath
            String apiPath = baseOpenApi.getApiPath();
            LOGGER.debug("动态api：{} 已绑定", apiPath);
            // 获取apiMethod
            String apiMethod = baseOpenApi.getApiMethod();
            try {
                RequestMethod requestMethod = RequestMethod.valueOf(apiMethod);
                dynamicRoute.addDynamicRoute(apiPath, DynamicController.class, "index", requestMethod);
            } catch (Exception e) {
                LOGGER.error("动态api：{} 绑定失败，" + baseOpenApi.toString(), apiPath);
//                throw new RuntimeException(baseOpenApi.toJSON(), e);
            }
        }
        //ApiWhitelistUtil.init(baseOpenApis);
    }

    @Override
    public int getOrder() {
        return 10;
    }
}