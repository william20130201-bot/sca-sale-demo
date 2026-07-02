package com.sca.api.feign;

import com.sca.api.dto.LoginUserDTO;
import com.sca.api.fallback.RemoteUserFallbackFactory;
import com.sca.common.core.result.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 系统服务 Feign 客户端
 * 供认证服务调用，获取用户信息
 */
@FeignClient(name = "sca-system", contextId = "remoteUserService", fallbackFactory = RemoteUserFallbackFactory.class)
public interface RemoteUserService {

    /**
     * 根据用户名查询用户信息（含密码、权限、角色）
     * 该接口为内部接口，仅供服务间调用
     */
    @GetMapping("/system/user/inner/getByUsername/{username}")
    R<LoginUserDTO> getByUsername(@PathVariable("username") String username);

    /**
     * 根据用户ID查询用户信息
     */
    @GetMapping("/system/user/inner/getInfo/{userId}")
    R<LoginUserDTO> getInfo(@PathVariable("userId") Long userId);
}
