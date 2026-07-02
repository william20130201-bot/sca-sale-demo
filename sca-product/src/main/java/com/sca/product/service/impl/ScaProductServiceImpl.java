package com.sca.product.service.impl;

import lombok.RequiredArgsConstructor;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sca.api.dto.ProductDTO;
import com.sca.common.core.exception.BusinessException;
import com.sca.common.core.result.PageResult;
import com.sca.product.entity.ScaProduct;
import com.sca.product.mapper.ScaProductMapper;
import com.sca.product.service.ScaProductService;
import org.springframework.stereotype.Service;

/**
 * 商品服务实现
 */
@RequiredArgsConstructor
@Service
public class ScaProductServiceImpl implements ScaProductService {

    private final ScaProductMapper productMapper;

    /** 商品上架状�?*/
    private static final int STATUS_ON = 0;
    /** 商品下架状�?*/
    private static final int STATUS_OFF = 1;

    @Override
    public PageResult<ScaProduct> page(long pageNum, long pageSize, String name, Long categoryId, Integer status) {
        Page<ScaProduct> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ScaProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(name), ScaProduct::getName, name);
        wrapper.eq(categoryId != null, ScaProduct::getCategoryId, categoryId);
        wrapper.eq(status != null, ScaProduct::getStatus, status);
        wrapper.orderByDesc(ScaProduct::getId);
        productMapper.selectPage(page, wrapper);
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    @Override
    public ScaProduct getById(Long id) {
        return productMapper.selectById(id);
    }

    @Override
    public void add(ScaProduct product) {
        // 校验商品编码唯一
        if (StrUtil.isNotBlank(product.getCode())) {
            LambdaQueryWrapper<ScaProduct> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ScaProduct::getCode, product.getCode());
            if (productMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("商品编码已存在!");
            }
        }
        if (product.getStatus() == null) {
            product.setStatus(STATUS_OFF);
        }
        if (product.getStock() == null) {
            product.setStock(0);
        }
        productMapper.insert(product);
    }

    @Override
    public void update(ScaProduct product) {
        productMapper.updateById(product);
    }

    @Override
    public void delete(Long id) {
        productMapper.deleteById(id);
    }

    /**
     * 上架
     */
    @Override
    public void onShelf(Long id) {
        ScaProduct product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在!");
        }
        ScaProduct update = new ScaProduct();
        update.setId(id);
        update.setStatus(STATUS_ON);
        productMapper.updateById(update);
    }

    /**
     * 下架
     */
    @Override
    public void offShelf(Long id) {
        ScaProduct product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在!");
        }
        ScaProduct update = new ScaProduct();
        update.setId(id);
        update.setStatus(STATUS_OFF);
        productMapper.updateById(update);
    }

    /**
     * 内部接口：根据ID查询商品（供 Feign 调用�?
     */
    @Override
    public ProductDTO innerGetById(Long id) {
        ScaProduct product = productMapper.selectById(id);
        if (product == null) {
            return null;
        }
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setCode(product.getCode());
        dto.setPrice(product.getPrice());
        dto.setStatus(product.getStatus());
        return dto;
    }
}

