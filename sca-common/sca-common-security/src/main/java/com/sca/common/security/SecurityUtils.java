package com.sca.common.security;

import com.sca.common.core.exception.BusinessException;
import com.sca.common.core.utils.Constants;
import com.sca.common.core.utils.JwtUtils;
import io.jsonwebtoken.Claims;

import javax.servlet.http.HttpServletRequest;
import java.util.HashSet;
import java.util.List;

/**
 * 安全工具类
 * 提供 token 解析、获取当前登录用户等功能
 */
public class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * 从请求头中获取 token（去掉前缀）
     */
    public static String getToken(HttpServletRequest request) {
        String token = request.getHeader(Constants.TOKEN_HEADER);
        if (token != null && token.startsWith(Constants.TOKEN_PREFIX)) {
            token = token.substring(Constants.TOKEN_PREFIX.length());
        }
        return token;
    }

    /**
     * 从 token 中解析用户ID
     */
    public static Long getUserId(String token) {
        Claims claims = JwtUtils.parseToken(token);
        return toLong(claims.get("userId"));
    }

    /**
     * 从 token 中解析用户名
     */
    public static String getUsername(String token) {
        return JwtUtils.parseToken(token).get("username", String.class);
    }

    /**
     * 获取当前登录用户（从 UserContext 中获取）
     * 如果未登录则抛出异常
     */
    public static LoginUser currentUser() {
        LoginUser user = UserContext.get();
        if (user == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        return user;
    }

    /**
     * 获取当前登录用户ID
     */
    public static Long currentUserId() {
        return currentUser().getUserId();
    }

    /**
     * 获取当前登录用户名
     */
    public static String currentUsername() {
        return currentUser().getUsername();
    }

    /**
     * 根据 Claims 构建登录用户对象
     */
    @SuppressWarnings("unchecked")
    public static LoginUser buildLoginUser(Claims claims) {
        LoginUser user = new LoginUser();
        user.setUserId(toLong(claims.get("userId")));
        user.setUsername((String) claims.get("username"));
        user.setNickname((String) claims.get("nickname"));
        user.setDeptId(toLong(claims.get("deptId")));
        Object perms = claims.get("permissions");
        if (perms instanceof List) {
            user.setPermissions(new HashSet<>((List<String>) perms));
        } else {
            user.setPermissions(new HashSet<>());
        }
        Object roles = claims.get("roles");
        if (roles instanceof List) {
            user.setRoles(new HashSet<>((List<String>) roles));
        } else {
            user.setRoles(new HashSet<>());
        }
        return user;
    }

    /**
     * 将 Object 转为 Long（兼容 Integer/Long）
     */
    private static Long toLong(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof Number) {
            return ((Number) obj).longValue();
        }
        return Long.valueOf(obj.toString());
    }
}
