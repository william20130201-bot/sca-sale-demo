package com.sca.inventory.service;

import com.sca.common.core.result.PageResult;
import com.sca.inventory.dto.StockDTO;
import com.sca.inventory.entity.ScaInventory;
import com.sca.inventory.entity.ScaInventoryLog;

/**
 * 库存服务接口
 */
public interface ScaInventoryService {

    /**
     * 分页查询库存
     */
    PageResult<ScaInventory> page(long pageNum, long pageSize, String productName);

    /**
     * 根据商品ID查询库存
     */
    ScaInventory getByProductId(Long productId);

    /**
     * 入库
     */
    void stockIn(StockDTO dto);

    /**
     * 出库
     */
    void stockOut(StockDTO dto);

    /**
     * 分页查询库存变动日志
     */
    PageResult<ScaInventoryLog> logPage(long pageNum, long pageSize, Long productId, Integer type);
}
