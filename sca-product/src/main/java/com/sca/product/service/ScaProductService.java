package com.sca.product.service;

import com.sca.api.dto.ProductDTO;
import com.sca.common.core.result.PageResult;
import com.sca.product.entity.ScaProduct;

/**
 * 商品服务接口
 */
public interface ScaProductService {

    /**
     * 分页查询商品
     */
    PageResult<ScaProduct> page(long pageNum, long pageSize, String name, Long categoryId, Integer status);

    /**
     * 根据ID查询商品
     */
    ScaProduct getById(Long id);

    /**
     * 新增商品
     */
    void add(ScaProduct product);

    /**
     * 修改商品
     */
    void update(ScaProduct product);

    /**
     * 删除商品
     */
    void delete(Long id);

    /**
     * 上架
     */
    void onShelf(Long id);

    /**
     * 下架
     */
    void offShelf(Long id);

    /**
     * 内部接口：根据ID查询商品（供 Feign 调用）
     */
    ProductDTO innerGetById(Long id);
}
