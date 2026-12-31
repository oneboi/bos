package com.oneboi.websockettest.utils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;

public class RequestUtil {
    /**
     * 获取请求体
     * @param request HttpServletRequest
     * @return
     */
    public static String getRequestBody(HttpServletRequest request) {
        StringBuilder body = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return body.toString();
    }

    /**
     * 获取请求头
     * @param request HttpServletRequest
     * @return
     */
    public static String getRequestHeaders(HttpServletRequest request) {
        StringBuilder headers = new StringBuilder();
        request.getHeaderNames().asIterator().forEachRemaining(headerName -> {
            headers.append(headerName).append(": ").append(request.getHeader(headerName)).append("\n");
        });
        return headers.toString();
    }

    /**
     * 获取响应头
     * @param response
     * @return
     */
    public static String getResponseHeaders(HttpServletResponse response) {
        StringBuilder headers = new StringBuilder();
        response.getHeaderNames().forEach(headerName -> {
            headers.append(headerName).append(": ").append(response.getHeader(headerName)).append("\n");
        });
        return headers.toString();
    }
}