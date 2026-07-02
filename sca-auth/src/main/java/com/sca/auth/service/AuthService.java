package com.sca.auth.service;

import com.sca.auth.dto.LoginDTO;
import com.sca.auth.dto.LoginVO;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 登录
     */
    LoginVO login(LoginDTO dto);

    /**
     * 退出登录
     */
    void logout(String token);
}
