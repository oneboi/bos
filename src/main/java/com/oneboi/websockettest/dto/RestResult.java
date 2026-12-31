package com.oneboi.websockettest.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RestResult {

    private static final String ERR_MSG = "操作失败";

    private static final String SUC_MSG = "操作成功";

    private static final int SUC_CODE = 200;

    private static final int ERR_CODE = 500;

    protected int code;
    protected String msg;
    /**
     * 链路追踪ID
     */
    private String traceId;
    private Object data;
    private Object extra;

    protected RestResult() {
    }

    protected RestResult(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    protected RestResult(int code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static RestResult get(int code, String msg) {
        return new RestResult(code, msg);
    }

    public static RestResult get(int code, String msg, Object data) {
        return new RestResult(code, msg, data);
    }

    public static RestResult ok() {
        return new RestResult(SUC_CODE, SUC_MSG);
    }

    public static RestResult ok(boolean isOk) {
        if (isOk) {
            return new RestResult(SUC_CODE, SUC_MSG);
        } else {
            return new RestResult(ERR_CODE, ERR_MSG);
        }
    }

    public static RestResult ok(Object data) {
        return new RestResult(SUC_CODE, SUC_MSG, data);
    }

    public static RestResult success() {
        return new RestResult(SUC_CODE, SUC_MSG);
    }

    public static RestResult success(Object data) {
        return new RestResult(SUC_CODE, SUC_MSG, data);
    }

    public static RestResult success(Object data, Object extra) {
        RestResult result = new RestResult(SUC_CODE, SUC_MSG, data);
        result.extra = extra;
        return result;
    }
}
