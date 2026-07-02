package com.sca.auth.service.impl;

import com.sca.api.dto.LoginUserDTO;
import com.sca.auth.dto.LoginDTO;
import com.sca.auth.dto.LoginVO;
import com.sca.auth.service.AuthService;
import com.sca.api.feign.RemoteUserService;
import com.sca.common.core.enums.ResultCode;
import com.sca.common.core.exception.BusinessException;
import com.sca.common.core.result.R;
import com.sca.common.core.utils.Constants;
import com.sca.common.core.utils.JwtUtils;
import com.sca.common.redis.RedisService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现
 * 登录流程：远程查询用�?-> 校验状�?-> BCrypt 比对密码 -> 生成 JWT -> 存入 Redis
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class AuthServiceImpl implements AuthService {

    private final RemoteUserService remoteUserService;

    private final RedisService redisService;

    /** BCrypt 密码编码�?*/
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public LoginVO login(LoginDTO dto) {
        // 1. 远程调用系统服务查询用户
        R<LoginUserDTO> result = remoteUserService.getByUsername(dto.getUsername());
        if (result == null || result.getData() == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        LoginUserDTO user = result.getData();

        // 2. 校验账号状态（0 正常�? 禁用�?
        if (user.getStatus() != null && user.getStatus() == 1) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        // 3. BCrypt 比对密码
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }

        // 4. 构建 JWT 载荷
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getUserId());
        claims.put("username", user.getUsername());
        claims.put("nickname", user.getNickname());
        claims.put("deptId", user.getDeptId());
        claims.put("permissions", user.getPermissions());
        claims.put("roles", user.getRoles());

        // 5. 生成 token
        String token = JwtUtils.createToken(claims);

        // 6. 存入 Redis（key=login_tokens:userId�?小时过期�?
        String redisKey = Constants.LOGIN_TOKEN_KEY + user.getUserId();
        redisService.set(redisKey, token, JwtUtils.EXPIRATION, TimeUnit.MILLISECONDS);

        log.info("用户 [{}] 登录成功", user.getUsername());

        // 7. 组装返回结果
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getUserId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRoles(user.getRoles());
        vo.setPermissions(user.getPermissions());
        return vo;
    }

    @Override
    public void logout(String token) {
        if (token != null && token.startsWith(Constants.TOKEN_PREFIX)) {
            token = token.substring(Constants.TOKEN_PREFIX.length());
        }
        if (token == null || token.isEmpty()) {
            return;
        }
        try {
            // 解析 token 获取用户ID，删�?Redis 中的登录信息
            Claims claims = JwtUtils.parseToken(token);
            Long userId = Long.valueOf(String.valueOf(claims.get("userId")));
            String redisKey = Constants.LOGIN_TOKEN_KEY + userId;
            redisService.delete(redisKey);
            log.info("用户 [{}] 退出登录", claims.get("username"));
        } catch (Exception e) {
            log.warn("退出登录时解析 token 失败: {}", e.getMessage());
        }
    }
}

