package com.sca.api.fallback;

import com.sca.api.dto.LoginUserDTO;
import com.sca.api.feign.RemoteUserService;
import com.sca.common.core.result.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 系统服务 Feign 降级工厂
 * 当调用系统服务失败时返回降级结果
 */
@Slf4j
@Component
public class RemoteUserFallbackFactory implements FallbackFactory<RemoteUserService> {

    @Override
    public RemoteUserService create(Throwable cause) {
        log.error("调用系统服务失败: {}", cause.getMessage());
        return new RemoteUserService() {
            @Override
            public R<LoginUserDTO> getByUsername(String username) {
                return R.fail("获取用户信息失败：" + cause.getMessage());
            }

            @Override
            public R<LoginUserDTO> getInfo(Long userId) {
                return R.fail("获取用户信息失败：" + cause.getMessage());
            }
        };
    }
}
