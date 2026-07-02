package com.sca.common.core.enums;

/**
 * 系统状态码枚举
 */
public enum ResultCode {

    /** 成功 */
    SUCCESS(200, "操作成功"),
    /** 系统失败 */
    FAILED(500, "操作失败"),
    /** 未认证 */
    UNAUTHORIZED(401, "未认证或认证已失效"),
    /** 无权限 */
    FORBIDDEN(403, "无权限访问"),
    /** 资源不存在 */
    NOT_FOUND(404, "资源不存在"),
    /** 参数错误 */
    PARAM_ERROR(400, "参数校验错误"),

    /** 用户不存在 */
    USER_NOT_EXIST(1001, "用户不存在"),
    /** 密码错误 */
    USER_PASSWORD_ERROR(1002, "用户名或密码错误"),
    /** 账号禁用 */
    ACCOUNT_DISABLED(1003, "账号已禁用"),
    /** token 无效 */
    TOKEN_INVALID(1004, "Token无效"),
    /** token 过期 */
    TOKEN_EXPIRED(1005, "Token已过期");

    private final int code;
    private final String msg;

    ResultCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
