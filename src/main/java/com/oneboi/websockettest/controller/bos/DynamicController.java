package com.oneboi.websockettest.controller.bos;

import com.oneboi.websockettest.entity.OpenApi;
import com.oneboi.websockettest.exception.BizException;
import com.oneboi.websockettest.mapper.bos.OpenApiMapper;
import com.oneboi.websockettest.utils.IsUtil;
import com.oneboi.websockettest.utils.JsonUtil;
import com.oneboi.websockettest.utils.RequestUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@AllArgsConstructor
@RestController
public class DynamicController {

//    private BusinessExecutor businessExecutor;
//    private OpenApiService openApiService;
//    private BusinessFlowRoutingService businessFlowRoutingService;
//    private DynamicApiSecurityService securityService;
    @Autowired
    private OpenApiMapper openApiMapper;
    public Object index(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String uri = request.getRequestURI();
        Map<String, Object> params = getMergedParams(request);
        OpenApi api = openApiMapper.queryByUrl(uri);
        IsUtil.requireNonEmpty(api, () -> new BizException("接口不存在"));
        String flowMark = api.getHandlerMark();
        Map<String, String> headers = getHttpHeadersAsMap(request);
//        // 验签
//        securityService.verifySignature(api, headers, params);
//        // 解密
//        securityService.decrypt(api, headers, params);
//        Object bizData = getBizData(api, headers, params);
//        HashMap<String, Object> requestParams = new HashMap<>();
//        requestParams.put("header", headers);
//        requestParams.put("body", bizData);
//        FlowRoutingSelection selection = businessFlowRoutingService.selectFlow(flowMark, headers, bizData);
//        var flow = selection.flow();
//        log.info("http request params:{},flowNo:{},selectedFlowVersion:{}", JSONUtil.toJsonStr(requestParams),
//                flow.getFlowNo(), selection.decision().version());
//        flow.resetParams(requestParams);
//        businessExecutor.execute(flow, FlowBootMode.HTTP);
//        Object result = flow.getVariableRequired(api.getApiResultExp());
//        return FileResponseUtil.handleResult(result, response);

        return api.getApiPath();
    }

    /**
     * 获取参数
     * 先获取 queryString 中的参数，再获取 body 中的参数，如果key存在，则覆盖 queryString 中的参数
     * @param request
     * @return
     */
    public static Map<String, Object> getMergedParams(HttpServletRequest request) {
        Map<String, Object> params = new HashMap<>();

        // 1. 获取 queryString 中的参数
        Map<String, String[]> queryMap = request.getParameterMap();
        for (Map.Entry<String, String[]> entry : queryMap.entrySet()) {
            String key = entry.getKey();
            String[] values = entry.getValue();
            if (values != null && values.length > 0) {
                params.put(key, values[0]);  // 这里只取第一个值，多个值可以自行处理
            }
        }

        // 2. 获取 body 中的 JSON 参数
        String body = RequestUtil.getRequestBody(request);
        if (!IsUtil.isEmpty(body)) {
            try {
                Map<String, Object> bodyParams = JsonUtil.parseObject(body); // 你原来的解析工具
                if (bodyParams != null) {
                    // 用 body 的值覆盖 query 参数
                    params.putAll(bodyParams);
                }
            } catch (Exception e) {
                log.debug("解析 Body JSON 失败: {}", body, e);
            }
        }

        return params;
    }



    static Map<String, String> getHttpHeadersAsMap(HttpServletRequest request) {
        Map<String, String> headersMap = new HashMap<>();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            String headerValue = request.getHeader(headerName);
            headersMap.put(headerName, headerValue);
        }
        return headersMap;
    }

    static Object getBizData(OpenApi api, Map<String, String> headers, Map<String, Object> body) {
        String apiSign = api.getApiSign();
        if (IsUtil.isEmpty(apiSign))
            return body;
        String apiBizContentField = api.getApiBizContent();
        if (IsUtil.isEmpty(apiBizContentField))
            return body;
        String format = "json";
        Object apiBizContent = "";
        if (headers.containsKey("format")) {
            format = headers.get("format");
        } else if (body.containsKey("format")) {
            format = body.get("format").toString();
        }
        if (headers.containsKey(apiBizContentField)) {
            apiBizContent = headers.get(apiBizContentField);
        } else {
            apiBizContent = body.getOrDefault(apiBizContentField, body);
        }
        if (format.equalsIgnoreCase("json")) {
            // TODO
            return  null;
            //return ToJson.exec(apiBizContent);
        } else {
            return apiBizContent;
        }
    }

}

