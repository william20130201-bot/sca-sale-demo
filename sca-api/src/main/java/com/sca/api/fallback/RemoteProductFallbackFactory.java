package com.sca.api.fallback;

import com.sca.api.dto.ProductDTO;
import com.sca.api.feign.RemoteProductService;
import com.sca.common.core.result.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 商品服务 Feign 降级工厂
 */
@Slf4j
@Component
public class RemoteProductFallbackFactory implements FallbackFactory<RemoteProductService> {

    @Override
    public RemoteProductService create(Throwable cause) {
        log.error("调用商品服务失败: {}", cause.getMessage());
        return new RemoteProductService() {
            @Override
            public R<ProductDTO> getById(Long id) {
                return R.fail("获取商品信息失败：" + cause.getMessage());
            }
        };
    }
}
