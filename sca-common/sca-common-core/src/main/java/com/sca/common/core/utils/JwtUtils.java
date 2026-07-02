package com.sca.common.core.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.Map;

/**
 * JWT 工具类
 * 用于生成和解析 token
 */
public class JwtUtils {

    /** 签名密钥（生产环境应从配置中心读取） */
    public static final String SECRET = "sca-sale-demo-secret-key-2024-very-long";
    /** 默认过期时间：2 小时（毫秒） */
    public static final long EXPIRATION = 2 * 60 * 60 * 1000L;

    private JwtUtils() {
    }

    /**
     * 生成 token（使用默认密钥和过期时间）
     *
     * @param claims 载荷信息
     * @return token 字符串
     */
    public static String createToken(Map<String, Object> claims) {
        return createToken(claims, SECRET, EXPIRATION);
    }

    /**
     * 生成 token
     *
     * @param claims     载荷信息
     * @param secret     签名密钥
     * @param expiration 过期时间（毫秒）
     * @return token 字符串
     */
    public static String createToken(Map<String, Object> claims, String secret, long expiration) {
        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(SignatureAlgorithm.HS256, secret)
                .compact();
    }

    /**
     * 解析 token（使用默认密钥）
     */
    public static Claims parseToken(String token) {
        return parseToken(token, SECRET);
    }

    /**
     * 解析 token
     */
    public static Claims parseToken(String token, String secret) {
        return Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 判断 token 是否过期（默认密钥）
     */
    public static boolean isExpired(String token) {
        return isExpired(token, SECRET);
    }

    /**
     * 判断 token 是否过期
     */
    public static boolean isExpired(String token, String secret) {
        try {
            return parseToken(token, secret).getExpiration().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
}
