package com.sca.common.security;

/**
 * 用户上下文
 * 基于 ThreadLocal 存储当前线程的登录用户
 * 由拦截器在请求开始时设置，请求结束时清除
 */
public class UserContext {

    private static final ThreadLocal<LoginUser> CONTEXT = new ThreadLocal<>();

    /**
     * 设置当前登录用户
     */
    public static void set(LoginUser user) {
        CONTEXT.set(user);
    }

    /**
     * 获取当前登录用户
     */
    public static LoginUser get() {
        return CONTEXT.get();
    }

    /**
     * 清除当前登录用户
     */
    public static void remove() {
        CONTEXT.remove();
    }
}
