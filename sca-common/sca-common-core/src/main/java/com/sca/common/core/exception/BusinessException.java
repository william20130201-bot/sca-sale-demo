package com.sca.common.core.exception;

import com.sca.common.core.enums.ResultCode;
import lombok.Getter;

/**
 * 业务异常
 * 用于在业务逻辑中抛出可预知的错误
 */
@Getter
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** 错误状态码 */
    private final int code;

    public BusinessException(String msg) {
        super(msg);
        this.code = ResultCode.FAILED.getCode();
    }

    public BusinessException(int code, String msg) {
        super(msg);
        this.code = code;
    }

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMsg());
        this.code = resultCode.getCode();
    }
}
