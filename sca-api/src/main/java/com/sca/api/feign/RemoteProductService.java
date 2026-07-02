package com.sca.api.feign;

import com.sca.api.dto.ProductDTO;
import com.sca.api.fallback.RemoteProductFallbackFactory;
import com.sca.common.core.result.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 商品服务 Feign 客户端
 * 供库存服务调用，校验商品是否存在
 */
@FeignClient(name = "sca-product", contextId = "remoteProductService", fallbackFactory = RemoteProductFallbackFactory.class)
public interface RemoteProductService {

    /**
     * 根据商品ID查询商品信息
     */
    @GetMapping("/product/inner/getById/{id}")
    R<ProductDTO> getById(@PathVariable("id") Long id);
}
