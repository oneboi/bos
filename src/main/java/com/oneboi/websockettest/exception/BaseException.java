package com.oneboi.websockettest.exception;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;

@Getter
@Setter
public class BaseException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 错误提示
     */
    protected String message;

    /**
     * 错误码
     */
    protected Integer code;

    /**
     * 详细信息
     */
    protected String detailMessage;

    /**
     * 空构造方法，避免反序列化问题
     */
    public BaseException() {
    }

    public BaseException(String message,Throwable cause) {
        super(cause);
        this.message = message;
    }
    public BaseException(String message) {
        this.message = message;
    }

    public BaseException(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public BaseException(Integer code, String message, String detailMessage) {
        this.code = code;
        this.message = message;
        this.detailMessage = detailMessage;
    }
}
