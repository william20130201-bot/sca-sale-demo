package com.sca.inventory.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sca.api.dto.ProductDTO;
import com.sca.api.feign.RemoteProductService;
import com.sca.common.core.exception.BusinessException;
import com.sca.common.core.result.PageResult;
import com.sca.common.core.result.R;
import com.sca.inventory.dto.StockDTO;
import com.sca.inventory.entity.ScaInventory;
import com.sca.inventory.entity.ScaInventoryLog;
import com.sca.inventory.mapper.ScaInventoryLogMapper;
import com.sca.inventory.mapper.ScaInventoryMapper;
import com.sca.inventory.service.ScaInventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 库存服务实现
 * 入库：校验商品 -> 新增或累加库存 -> 记录日志
 * 出库：校验库存是否充足 -> 扣减库存 -> 记录日志
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ScaInventoryServiceImpl implements ScaInventoryService {

    private final ScaInventoryMapper inventoryMapper;

    private final ScaInventoryLogMapper inventoryLogMapper;

    private final RemoteProductService remoteProductService;

    /** 入库类型 */
    private static final int TYPE_IN = 1;
    /** 出库类型 */
    private static final int TYPE_OUT = 2;

    @Override
    public PageResult<ScaInventory> page(long pageNum, long pageSize, String productName) {
        Page<ScaInventory> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ScaInventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(productName), ScaInventory::getProductName, productName);
        wrapper.orderByDesc(ScaInventory::getId);
        inventoryMapper.selectPage(page, wrapper);
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    @Override
    public ScaInventory getByProductId(Long productId) {
        LambdaQueryWrapper<ScaInventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScaInventory::getProductId, productId);
        return inventoryMapper.selectOne(wrapper);
    }

    /**
     * 入库
     * 
     * ⚠️ 分布式事务一致性最佳实践：
     * 1. 远程调用移出@Transactional事务范围，避免分布式事务问题
     * 2. 远程调用失败直接抛异常，不进入本地事务
     * 3. 本地事务只操作本地数据库，保证一致性
     * 
     * 老爹理解：就像点外卖，先确认商家有货（远程查询），再下单付款（本地事务）
     */
    @Override
    public void stockIn(StockDTO dto) {
        // 1. 远程调用商品服务（事务外），校验商品是否存在并获取商品名称
        // ↓ 为什么移出事务？避免远程调用失败导致本地事务回滚，但远程服务无感知
        R<ProductDTO> result = remoteProductService.getById(dto.getProductId());
        if (result == null || result.getData() == null) {
            throw new BusinessException("商品不存在");  // ← 远程调用失败直接抛异常，不进入本地事务
        }
        String productName = result.getData().getName();

        // 2-4. 本地事务操作（事务内），调用私有方法执行本地数据库操作
        doStockIn(dto, productName);  // ← 将远程调用结果传入私有方法，保证事务一致性
        
        log.info("商品 [{}] 入库 {} 件", productName, dto.getQuantity());
    }
    
    /**
     * 入库本地事务（私有方法）
     * 
     * ⚠️ @Transactional只管理本地事务（库存表+日志表），不涉及远程调用
     * 老爹理解：就像付款，要么成功要么失败，不会出现"付款成功但商家不知道"的情况
     */
    @Transactional(rollbackFor = Exception.class)
    private void doStockIn(StockDTO dto, String productName) {
        // 2. 查询库存记录，存在则累加，不存在则新增
        ScaInventory inventory = getByProductId(dto.getProductId());
        if (inventory == null) {
            inventory = new ScaInventory();
            inventory.setProductId(dto.getProductId());
            inventory.setProductName(productName);
            inventory.setQuantity(dto.getQuantity());
            inventoryMapper.insert(inventory);
        } else {
            inventory.setQuantity(inventory.getQuantity() + dto.getQuantity());
            inventoryMapper.updateById(inventory);
        }

        // 3. 记录入库日志
        ScaInventoryLog logEntry = new ScaInventoryLog();
        logEntry.setProductId(dto.getProductId());
        logEntry.setProductName(productName);
        logEntry.setType(TYPE_IN);
        logEntry.setQuantity(dto.getQuantity());
        logEntry.setOperator(dto.getOperator());
        logEntry.setRemark(dto.getRemark());
        inventoryLogMapper.insert(logEntry);
    }

    /**
     * 出库
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void stockOut(StockDTO dto) {
        // 1. 查询库存记录
        ScaInventory inventory = getByProductId(dto.getProductId());
        if (inventory == null) {
            throw new BusinessException("该商品无库存记录");
        }
        // 2. 校验库存是否充足
        if (inventory.getQuantity() < dto.getQuantity()) {
            throw new BusinessException("库存不足，当前库存：" + inventory.getQuantity());
        }
        // 3. 扣减库存
        inventory.setQuantity(inventory.getQuantity() - dto.getQuantity());
        inventoryMapper.updateById(inventory);

        // 4. 记录出库日志
        ScaInventoryLog logEntry = new ScaInventoryLog();
        logEntry.setProductId(dto.getProductId());
        logEntry.setProductName(inventory.getProductName());
        logEntry.setType(TYPE_OUT);
        logEntry.setQuantity(dto.getQuantity());
        logEntry.setOperator(dto.getOperator());
        logEntry.setRemark(dto.getRemark());
        inventoryLogMapper.insert(logEntry);

        log.info("商品 [{}] 出库 {} 件", inventory.getProductName(), dto.getQuantity());
    }

    /**
     * 分页查询库存变动日志
     */
    @Override
    public PageResult<ScaInventoryLog> logPage(long pageNum, long pageSize, Long productId, Integer type) {
        Page<ScaInventoryLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ScaInventoryLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(productId != null, ScaInventoryLog::getProductId, productId);
        wrapper.eq(type != null, ScaInventoryLog::getType, type);
        wrapper.orderByDesc(ScaInventoryLog::getId);
        inventoryLogMapper.selectPage(page, wrapper);
        return new PageResult<>(page.getTotal(), page.getRecords());
    }
}
