package com.campus.errand.common;

/**
 * 业务异常，抛出后由全局异常处理器转换为标准响应
 */
public class BizException extends RuntimeException {

    private final Integer code;

    public BizException(String message) {
        this(500, message);
    }

    public BizException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}
