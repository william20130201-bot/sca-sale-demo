package com.sca.common.core.utils;

/**
 * 系统通用常量
 */
public final class Constants {

    private Constants() {
    }

    /** token 请求头名称 */
    public static final String TOKEN_HEADER = "Authorization";
    /** token 前缀 */
    public static final String TOKEN_PREFIX = "Bearer ";
    /** Redis 中登录用户 token 的 key 前缀 */
    public static final String LOGIN_TOKEN_KEY = "login_tokens:";
    /** 请求头中的用户ID（网关鉴权后透传） */
    public static final String HEADER_USER_ID = "X-User-Id";
    /** 请求头中的用户名（网关鉴权后透传） */
    public static final String HEADER_USERNAME = "X-Username";
}
